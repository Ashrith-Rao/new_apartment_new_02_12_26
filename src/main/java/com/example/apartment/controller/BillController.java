package com.example.apartment.controller;

import com.example.apartment.dto.BillResponse;
import com.example.apartment.dto.GenerateBillRequest;
import com.example.apartment.service.BillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<BillResponse>> generateBills(@Valid @RequestBody GenerateBillRequest request) {
        List<BillResponse> bills = billService.generateBills(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(bills);
    }

    @GetMapping
    public ResponseEntity<List<BillResponse>> getAllBills(@RequestParam(required = false) Long apartmentId) {
        return ResponseEntity.ok(billService.getAllBills(apartmentId));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BillResponse>> getOverdueBills() {
        return ResponseEntity.ok(billService.getOverdueBills());
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<BillResponse> payBill(@PathVariable Long id) {
        return ResponseEntity.ok(billService.payBill(id));
    }
}
