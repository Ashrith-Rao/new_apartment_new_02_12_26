package com.example.apartment;

import com.example.apartment.config.DataSeeder;
import com.example.apartment.model.Category;
import com.example.apartment.model.Priority;
import com.example.apartment.model.Status;
import com.example.apartment.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApartmentMaintenanceIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");
        jdbcTemplate.execute("TRUNCATE TABLE request_updates RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE maintenance_requests RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE bills RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE residents RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE staff RESTART IDENTITY");
        jdbcTemplate.execute("TRUNCATE TABLE apartments RESTART IDENTITY");
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
        dataSeeder.run();
    }

    @Test
    @DisplayName("1. Full happy path: create -> assign -> in_progress -> resolved -> feedback -> closed; 5 history rows; staff available again")
    void test1_fullHappyPath() throws Exception {
        // Step 1: Create request
        String createJson = """
                {
                    "title": "Tap leaking",
                    "description": "Kitchen tap leaking constantly",
                    "category": "PLUMBING",
                    "priority": "HIGH",
                    "residentId": 1
                }
                """;
        MvcResult createResult = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.category").value("PLUMBING"))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long requestId = createdNode.get("id").asLong();

        // Step 2: Assign staff 1 (Ravi, PLUMBING)
        mockMvc.perform(put("/api/requests/" + requestId + "/assign/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.staffId").value(1));

        // Verify staff 1 is now busy
        mockMvc.perform(get("/api/staff/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        // Step 3: Staff moves status to IN_PROGRESS
        mockMvc.perform(put("/api/requests/" + requestId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"remark\":\"Started work\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Step 4: Staff moves status to RESOLVED
        mockMvc.perform(put("/api/requests/" + requestId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"remark\":\"Washer replaced\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // Verify staff 1 is available again after RESOLVED
        mockMvc.perform(get("/api/staff/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        // Step 5: Resident gives feedback (closes request)
        mockMvc.perform(post("/api/requests/" + requestId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"feedback\":\"Quick fix\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.feedback").value("Quick fix"));

        // Step 6: Verify history has exactly 5 rows in order
        mockMvc.perform(get("/api/requests/" + requestId + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].status").value("OPEN"))
                .andExpect(jsonPath("$[1].status").value("ASSIGNED"))
                .andExpect(jsonPath("$[2].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[3].status").value("RESOLVED"))
                .andExpect(jsonPath("$[4].status").value("CLOSED"));
    }

    @Test
    @DisplayName("2. Skip a status: OPEN -> RESOLVED returns 400")
    void test2_skipStatusReturns400() throws Exception {
        String createJson = """
                {
                    "title": "Tap leaking",
                    "description": "Kitchen tap",
                    "category": "PLUMBING",
                    "priority": "HIGH",
                    "residentId": 1
                }
                """;
        MvcResult res = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn();
        long reqId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        // Attempting OPEN -> RESOLVED
        mockMvc.perform(put("/api/requests/" + reqId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"remark\":\"Skipping directly to resolved\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Invalid status transition")));

        // Attempting OPEN -> CLOSED via PUT /status
        mockMvc.perform(put("/api/requests/" + reqId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\",\"remark\":\"Direct close\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("3. Assign electrician (staff 2) to PLUMBING request returns 400")
    void test3_assignSkillMismatchReturns400() throws Exception {
        String createJson = """
                {
                    "title": "Pipe broken",
                    "description": "Water flooding",
                    "category": "PLUMBING",
                    "priority": "URGENT",
                    "residentId": 1
                }
                """;
        MvcResult res = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn();
        long reqId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        // Staff 2 is Suresh (ELECTRICAL)
        mockMvc.perform(put("/api/requests/" + reqId + "/assign/2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("does not match")));
    }

    @Test
    @DisplayName("4. Assign a busy staff member returns 400")
    void test4_assignBusyStaffReturns400() throws Exception {
        // Create Request 1 and assign to Staff 1 (Ravi, PLUMBING)
        String req1 = """
                {"title":"Tap 1","description":"Leak","category":"PLUMBING","priority":"LOW","residentId":1}
                """;
        MvcResult res1 = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req1))
                .andExpect(status().isCreated())
                .andReturn();
        long id1 = objectMapper.readTree(res1.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(put("/api/requests/" + id1 + "/assign/1"))
                .andExpect(status().isOk());

        // Create Request 2 (PLUMBING)
        String req2 = """
                {"title":"Tap 2","description":"Leak","category":"PLUMBING","priority":"LOW","residentId":2}
                """;
        MvcResult res2 = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req2))
                .andExpect(status().isCreated())
                .andReturn();
        long id2 = objectMapper.readTree(res2.getResponse().getContentAsString()).get("id").asLong();

        // Try assigning Staff 1 who is already busy
        mockMvc.perform(put("/api/requests/" + id2 + "/assign/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("busy")));
    }

    @Test
    @DisplayName("5. Missing/invalid fields return 400 with fieldErrors")
    void test5_missingInvalidFieldsReturn400() throws Exception {
        // Missing title, category, priority, residentId
        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isMap())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.fieldErrors.priority").exists())
                .andExpect(jsonPath("$.fieldErrors.residentId").exists());

        // Invalid email format for resident
        String invalidResident = """
                {"name":"Test","email":"not-an-email","phone":"123","apartmentId":1}
                """;
        mockMvc.perform(post("/api/residents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidResident))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    @DisplayName("6. Unknown id returns 404 (apartments, residents, staff, requests, bills)")
    void test6_unknownIdReturns404() throws Exception {
        mockMvc.perform(get("/api/apartments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/residents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/staff/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/requests/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(post("/api/bills/999/pay"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("7. Feedback before RESOLVED returns 400; rating 0 or 6 returns 400")
    void test7_feedbackValidation() throws Exception {
        String reqJson = """
                {"title":"Door lock","description":"Stuck","category":"CARPENTRY","priority":"MEDIUM","residentId":1}
                """;
        MvcResult res = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqJson))
                .andExpect(status().isCreated())
                .andReturn();
        long reqId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        // 1. Feedback while status is OPEN
        mockMvc.perform(post("/api/requests/" + reqId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"feedback\":\"Too early\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("RESOLVED")));

        // Move to ASSIGNED -> IN_PROGRESS -> RESOLVED
        mockMvc.perform(put("/api/requests/" + reqId + "/assign/3")).andExpect(status().isOk());
        mockMvc.perform(put("/api/requests/" + reqId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        mockMvc.perform(put("/api/requests/" + reqId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"RESOLVED\"}")).andExpect(status().isOk());

        // 2. Rating = 0 (below min 1)
        mockMvc.perform(post("/api/requests/" + reqId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":0,\"feedback\":\"Terrible\"}"))
                .andExpect(status().isBadRequest());

        // 3. Rating = 6 (above max 5)
        mockMvc.perform(post("/api/requests/" + reqId + "/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":6,\"feedback\":\"Beyond perfect\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("8. Bill generation creates 3 bills; second call creates 0 new; pay works; second pay returns 400; overdue lists unpaid past-due")
    void test8_billGenerationAndPayment() throws Exception {
        LocalDate futureDueDate = LocalDate.now().plusMonths(1);
        String futureMonth = YearMonth.from(futureDueDate).toString();
        String billGen = """
                {
                    "billingMonth": "%s",
                    "amount": 2500.00,
                    "dueDate": "%s"
                }
                """.formatted(futureMonth, futureDueDate);

        // Initial generation: 3 bills created
        mockMvc.perform(post("/api/bills/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(billGen))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(3)));

        // Idempotent second call: 0 new bills created
        mockMvc.perform(post("/api/bills/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(billGen))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(0)));

        // Get bills
        MvcResult billsResult = mockMvc.perform(get("/api/bills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andReturn();

        JsonNode billsNode = objectMapper.readTree(billsResult.getResponse().getContentAsString());
        long firstBillId = billsNode.get(0).get("id").asLong();

        // Pay first bill
        mockMvc.perform(post("/api/bills/" + firstBillId + "/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paid").value(true))
                .andExpect(jsonPath("$.paidDate").exists());

        // Second payment returns 400
        mockMvc.perform(post("/api/bills/" + firstBillId + "/pay"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already paid")));

        // Generate overdue bills (dueDate in past)
        LocalDate pastDueDate = LocalDate.now().minusMonths(2);
        String pastMonth = YearMonth.from(pastDueDate).toString();
        String pastDueBill = """
                {
                    "billingMonth": "%s",
                    "amount": 2000.00,
                    "dueDate": "%s"
                }
                """.formatted(pastMonth, pastDueDate);
        mockMvc.perform(post("/api/bills/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pastDueBill))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(3)));

        // Overdue list should only return unpaid bills with past dueDate
        mockMvc.perform(get("/api/bills/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("9. Request filters (status, category, residentId) and staff filters (available, skill)")
    void test9_filters() throws Exception {
        // Create 2 requests with different category/resident
        mockMvc.perform(post("/api/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Plumbing req\",\"category\":\"PLUMBING\",\"priority\":\"LOW\",\"residentId\":1}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Cleaning req\",\"category\":\"CLEANING\",\"priority\":\"MEDIUM\",\"residentId\":2}"))
                .andExpect(status().isCreated());

        // Filter request by category PLUMBING
        mockMvc.perform(get("/api/requests?category=PLUMBING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category").value("PLUMBING"));

        // Filter request by status OPEN
        mockMvc.perform(get("/api/requests?status=OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Filter request by residentId 2
        mockMvc.perform(get("/api/requests?residentId=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].residentId").value(2));

        // Filter staff by skill CARPENTRY
        mockMvc.perform(get("/api/staff?skill=CARPENTRY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].skill").value("CARPENTRY"));

        // Filter staff by available true
        mockMvc.perform(get("/api/staff?available=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    @DisplayName("10. /api/reports/summary numbers are consistent with the data")
    void test10_reportSummaryConsistency() throws Exception {
        // Initial state: 0 requests, 4 staff available, 0 bills
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequests").value(0))
                .andExpect(jsonPath("$.requestsByStatus.OPEN").value(0))
                .andExpect(jsonPath("$.requestsByStatus.ASSIGNED").value(0))
                .andExpect(jsonPath("$.requestsByStatus.IN_PROGRESS").value(0))
                .andExpect(jsonPath("$.requestsByStatus.RESOLVED").value(0))
                .andExpect(jsonPath("$.requestsByStatus.CLOSED").value(0))
                .andExpect(jsonPath("$.staffAvailable").value(4))
                .andExpect(jsonPath("$.staffBusy").value(0))
                .andExpect(jsonPath("$.totalBills").value(0));

        // Create request and assign staff 1
        MvcResult res = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tap\",\"category\":\"PLUMBING\",\"priority\":\"HIGH\",\"residentId\":1}"))
                .andExpect(status().isCreated())
                .andReturn();
        long reqId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(put("/api/requests/" + reqId + "/assign/1")).andExpect(status().isOk());

        // Check report: totalRequests = 1, requestsByStatus.ASSIGNED = 1, staffAvailable = 3, staffBusy = 1
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequests").value(1))
                .andExpect(jsonPath("$.requestsByStatus.ASSIGNED").value(1))
                .andExpect(jsonPath("$.staffAvailable").value(3))
                .andExpect(jsonPath("$.staffBusy").value(1));
    }

    @Test
    @DisplayName("11. Delete of a referenced apartment returns 409")
    void test11_deleteReferencedApartmentReturns409() throws Exception {
        // Apartment 1 has Resident 1 seeded
        mockMvc.perform(delete("/api/apartments/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("Cannot delete apartment")));
    }

    @Test
    @DisplayName("12. Root URL and static frontend assets are served with HTTP 200")
    void test12_frontendRootAndStaticAssets() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Apex Living")));

        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/assets/logo.jpg"))
                .andExpect(status().isOk());
    }
}
