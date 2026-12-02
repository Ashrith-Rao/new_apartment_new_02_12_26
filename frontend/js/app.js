/**
 * Apex Living - Apartment Maintenance Management Portal
 * Core Client Application Logic (Vanilla JS)
 */

// Global Application State
const state = {
  activeTab: 'dashboard',
  summary: null,
  requests: [],
  staff: [],
  apartments: [],
  residents: [],
  bills: [],
  filters: {
    status: '',
    category: '',
    search: ''
  },
  currentHistoryRequestId: null,
  currentAssignRequestId: null,
  currentStatusRequestId: null,
  currentFeedbackRequestId: null,
  feedbackRating: 5
};

// Frontend-only demo configuration. No backend or network services are used.
const DEMO_STORAGE_KEY = 'apexLivingDemoDataV1';

const defaultDemoData = {
  apartments: [
    { id: 1, flatNumber: 'A-101', block: 'A', floor: 1 },
    { id: 2, flatNumber: 'A-102', block: 'A', floor: 1 },
    { id: 3, flatNumber: 'B-201', block: 'B', floor: 2 },
    { id: 4, flatNumber: 'B-202', block: 'B', floor: 2 }
  ],
  residents: [
    { id: 1, name: 'Anita Rao', email: 'anita@mail.com', phone: '9000011111', apartmentId: 1, flatNumber: 'A-101' },
    { id: 2, name: 'Kiran Kumar', email: 'kiran@mail.com', phone: '9000022222', apartmentId: 2, flatNumber: 'A-102' },
    { id: 3, name: 'Meera Shah', email: 'meera@mail.com', phone: '9000033333', apartmentId: 3, flatNumber: 'B-201' },
    { id: 4, name: 'Vikram Nair', email: 'vikram@mail.com', phone: '9000044444', apartmentId: 4, flatNumber: 'B-202' }
  ],
  staff: [
    { id: 1, name: 'Ravi', phone: '9111111111', skill: 'PLUMBING', available: true },
    { id: 2, name: 'Suresh', phone: '9222222222', skill: 'ELECTRICAL', available: true },
    { id: 3, name: 'Imran', phone: '9333333333', skill: 'CARPENTRY', available: false },
    { id: 4, name: 'Lakshmi', phone: '9444444444', skill: 'CLEANING', available: false }
  ],
  requests: [
    { id: 1, title: 'Kitchen sink pipe leakage', description: 'Water dripping beneath the kitchen sink U-bend trap.', category: 'PLUMBING', priority: 'HIGH', status: 'CLOSED', residentId: 1, residentName: 'Anita Rao', apartmentId: 1, flatNumber: 'A-101', staffId: 1, staffName: 'Ravi', rating: 5, feedback: 'Replaced washer promptly and tested for leaks.' },
    { id: 2, title: 'Bedroom ceiling fan regulator fault', description: 'Speed regulator sparks slightly at setting 3.', category: 'ELECTRICAL', priority: 'MEDIUM', status: 'RESOLVED', residentId: 2, residentName: 'Kiran Kumar', apartmentId: 2, flatNumber: 'A-102', staffId: 2, staffName: 'Suresh', rating: null, feedback: null },
    { id: 3, title: 'Main door hydraulic hinge loose', description: 'Front entrance door slams shut due to a misaligned closer arm.', category: 'CARPENTRY', priority: 'HIGH', status: 'IN_PROGRESS', residentId: 3, residentName: 'Meera Shah', apartmentId: 3, flatNumber: 'B-201', staffId: 3, staffName: 'Imran', rating: null, feedback: null },
    { id: 4, title: 'Balcony drain and shaft cleaning', description: 'Leaves and dust are blocking the rainwater outlet.', category: 'CLEANING', priority: 'LOW', status: 'ASSIGNED', residentId: 1, residentName: 'Anita Rao', apartmentId: 1, flatNumber: 'A-101', staffId: 4, staffName: 'Lakshmi', rating: null, feedback: null },
    { id: 5, title: 'Master bathroom tap leaking', description: 'Hot water mixer tap does not shut off completely.', category: 'PLUMBING', priority: 'HIGH', status: 'OPEN', residentId: 2, residentName: 'Kiran Kumar', apartmentId: 2, flatNumber: 'A-102', staffId: null, staffName: null, rating: null, feedback: null },
    { id: 6, title: 'Corridor LED sensor flickering', description: 'Motion-activated hallway light outside B-202 flickers.', category: 'ELECTRICAL', priority: 'MEDIUM', status: 'OPEN', residentId: 4, residentName: 'Vikram Nair', apartmentId: 4, flatNumber: 'B-202', staffId: null, staffName: null, rating: null, feedback: null }
  ],
  requestUpdates: [
    { id: 1, requestId: 1, status: 'OPEN', remark: 'Request created', updatedAt: '2026-11-24T09:15:00' },
    { id: 2, requestId: 1, status: 'ASSIGNED', remark: 'Assigned to staff Ravi', updatedAt: '2026-11-24T09:30:00' },
    { id: 3, requestId: 1, status: 'IN_PROGRESS', remark: 'Started sink trap inspection', updatedAt: '2026-11-24T11:00:00' },
    { id: 4, requestId: 1, status: 'RESOLVED', remark: 'Replaced worn washer and sealed joint', updatedAt: '2026-11-24T12:15:00' },
    { id: 5, requestId: 1, status: 'CLOSED', remark: 'Closed with rating 5', updatedAt: '2026-11-24T16:40:00' }
  ],
  bills: [
    { id: 1, apartmentId: 1, flatNumber: 'A-101', billingMonth: '2026-11', amount: 2500, dueDate: '2026-11-30', paid: true, paidDate: '2026-11-25' },
    { id: 2, apartmentId: 2, flatNumber: 'A-102', billingMonth: '2026-11', amount: 2500, dueDate: '2026-11-30', paid: false, paidDate: null },
    { id: 3, apartmentId: 3, flatNumber: 'B-201', billingMonth: '2026-11', amount: 2500, dueDate: '2026-11-30', paid: true, paidDate: '2026-11-28' },
    { id: 4, apartmentId: 4, flatNumber: 'B-202', billingMonth: '2026-11', amount: 2500, dueDate: '2026-11-30', paid: false, paidDate: null }
  ]
};

function loadDemoData() {
  try {
    const saved = localStorage.getItem(DEMO_STORAGE_KEY);
    return saved ? JSON.parse(saved) : JSON.parse(JSON.stringify(defaultDemoData));
  } catch (error) {
    console.warn('Demo data could not be restored. Loading defaults.', error);
    return JSON.parse(JSON.stringify(defaultDemoData));
  }
}

const demoData = loadDemoData();

function saveDemoData() {
  localStorage.setItem(DEMO_STORAGE_KEY, JSON.stringify(demoData));
}

function nextId(collection) {
  return collection.reduce((maximum, item) => Math.max(maximum, Number(item.id) || 0), 0) + 1;
}

function demoError(message, status = 400) {
  const error = new Error(message);
  error.status = status;
  error.data = { message, status };
  return error;
}

function addHistory(requestId, status, remark) {
  demoData.requestUpdates.push({
    id: nextId(demoData.requestUpdates),
    requestId,
    status,
    remark,
    updatedAt: new Date().toISOString()
  });
}

function clone(value) {
  return JSON.parse(JSON.stringify(value));
}

// Utilities & Notifications
function showToast(message, type = 'info') {
  const container = document.getElementById('toast-container');
  if (!container) return;

  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  
  const icon = type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ';
  toast.innerHTML = `<span style="font-weight: bold; font-size: 1.1rem;">${icon}</span> <span>${escapeHtml(message)}</span>`;
  
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateY(10px)';
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

function escapeHtml(str) {
  if (typeof str !== 'string') return str;
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

// Centralized local demo API compatible with all existing frontend API calls.
async function apiRequest(endpoint, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  const [pathAndQuery] = endpoint.split('?');
  const path = pathAndQuery.replace(/\/$/, '');
  const payload = options.body ? JSON.parse(options.body) : {};

  if (path === '/api/reports/summary') {
    const closedOrResolved = demoData.requests.filter(request => ['RESOLVED', 'CLOSED'].includes(request.status)).length;
    const openCount = demoData.requests.filter(request => request.status === 'OPEN').length;
    const ratedRequests = demoData.requests.filter(request => request.rating != null);
    const averageRating = ratedRequests.length
      ? ratedRequests.reduce((sum, request) => sum + Number(request.rating), 0) / ratedRequests.length
      : 0;
    const unpaidBills = demoData.bills.filter(bill => !bill.paid);

    return {
      totalRequests: demoData.requests.length,
      requestsByStatus: demoData.requests.reduce((counts, request) => {
        counts[request.status] = (counts[request.status] || 0) + 1;
        return counts;
      }, {}),
      staffAvailable: demoData.staff.filter(staff => staff.available).length,
      staffBusy: demoData.staff.filter(staff => !staff.available).length,
      averageRating,
      totalBills: demoData.bills.length,
      unpaidBills: unpaidBills.length,
      outstandingAmount: unpaidBills.reduce((sum, bill) => sum + Number(bill.amount), 0),
      closedOrResolved
    };
  }

  if (path === '/api/requests' && method === 'GET') {
    const query = endpoint.includes('?') ? new URLSearchParams(endpoint.split('?')[1]) : new URLSearchParams();
    let requests = clone(demoData.requests);
    if (query.get('status')) requests = requests.filter(request => request.status === query.get('status'));
    if (query.get('category')) requests = requests.filter(request => request.category === query.get('category'));
    return requests;
  }

  if (path === '/api/requests' && method === 'POST') {
    if (!payload.title || !payload.category || !payload.priority || !payload.residentId) {
      throw demoError('Title, category, priority, and resident are required.', 400);
    }
    const resident = demoData.residents.find(item => item.id === Number(payload.residentId));
    if (!resident) throw demoError('Resident not found.', 404);
    const apartment = demoData.apartments.find(item => item.id === resident.apartmentId);
    const request = {
      id: nextId(demoData.requests), title: payload.title.trim(), description: (payload.description || '').trim(),
      category: payload.category, priority: payload.priority, status: 'OPEN', residentId: resident.id,
      residentName: resident.name, apartmentId: resident.apartmentId,
      flatNumber: apartment ? apartment.flatNumber : resident.flatNumber, staffId: null, staffName: null,
      rating: null, feedback: null
    };
    demoData.requests.push(request);
    addHistory(request.id, 'OPEN', 'Request created');
    saveDemoData();
    return clone(request);
  }

  if (/^\/api\/requests\/\d+\/history$/.test(path) && method === 'GET') {
    const requestId = Number(path.split('/')[3]);
    if (!demoData.requests.some(request => request.id === requestId)) throw demoError('Maintenance request not found.', 404);
    return clone(demoData.requestUpdates.filter(update => update.requestId === requestId));
  }

  if (/^\/api\/requests\/\d+\/assign\/\d+$/.test(path) && method === 'PUT') {
    const parts = path.split('/');
    const requestId = Number(parts[3]);
    const staffId = Number(parts[5]);
    const request = demoData.requests.find(item => item.id === requestId);
    const staff = demoData.staff.find(item => item.id === staffId);
    if (!request) throw demoError('Maintenance request not found.', 404);
    if (!staff) throw demoError('Staff member not found.', 404);
    if (request.status !== 'OPEN') throw demoError('Only OPEN requests can be assigned.', 400);
    if (staff.skill !== request.category) throw demoError('Staff skill does not match the request category.', 400);
    if (!staff.available) throw demoError('Staff member is busy and cannot be assigned.', 400);

    staff.available = false;
    request.staffId = staff.id;
    request.staffName = staff.name;
    request.status = 'ASSIGNED';
    addHistory(request.id, 'ASSIGNED', `Assigned to staff ${staff.name}`);
    saveDemoData();
    return clone(request);
  }

  if (/^\/api\/requests\/\d+\/status$/.test(path) && method === 'PUT') {
    const requestId = Number(path.split('/')[3]);
    const request = demoData.requests.find(item => item.id === requestId);
    if (!request) throw demoError('Maintenance request not found.', 404);
    const validNext = { OPEN: 'ASSIGNED', ASSIGNED: 'IN_PROGRESS', IN_PROGRESS: 'RESOLVED' };
    if (validNext[request.status] !== payload.status) {
      throw demoError(`Cannot change request status from ${request.status} to ${payload.status}.`, 400);
    }
    request.status = payload.status;
    addHistory(request.id, payload.status, payload.remark || 'Status updated');
    saveDemoData();
    return clone(request);
  }

  if (/^\/api\/requests\/\d+\/feedback$/.test(path) && method === 'POST') {
    const requestId = Number(path.split('/')[3]);
    const request = demoData.requests.find(item => item.id === requestId);
    if (!request) throw demoError('Maintenance request not found.', 404);
    if (request.status !== 'RESOLVED') throw demoError('Feedback can only be submitted for RESOLVED requests.', 400);
    if (!Number.isInteger(Number(payload.rating)) || Number(payload.rating) < 1 || Number(payload.rating) > 5) {
      throw demoError('Rating must be a whole number from 1 to 5.', 400);
    }
    request.rating = Number(payload.rating);
    request.feedback = (payload.feedback || 'Work completed to satisfaction').trim();
    request.status = 'CLOSED';
    if (request.staffId) {
      const staff = demoData.staff.find(item => item.id === request.staffId);
      if (staff) staff.available = true;
    }
    addHistory(request.id, 'CLOSED', `Closed with rating ${request.rating}: ${request.feedback}`);
    saveDemoData();
    return clone(request);
  }

  if (path === '/api/staff' && method === 'GET') return clone(demoData.staff);
  if (path === '/api/staff' && method === 'POST') {
    if (!payload.name || !payload.phone || !payload.skill) throw demoError('Name, phone, and skill are required.', 400);
    if (!/^\d{10}$/.test(payload.phone)) throw demoError('Phone number must contain exactly 10 digits.', 400);
    const staff = { id: nextId(demoData.staff), name: payload.name.trim(), phone: payload.phone.trim(), skill: payload.skill, available: true };
    demoData.staff.push(staff);
    saveDemoData();
    return clone(staff);
  }

  if (path === '/api/apartments' && method === 'GET') return clone(demoData.apartments);
  if (path === '/api/apartments' && method === 'POST') {
    if (!payload.flatNumber || !payload.block || payload.floor === undefined || payload.floor === null) {
      throw demoError('Flat number, block, and floor are required.', 400);
    }
    if (demoData.apartments.some(item => item.flatNumber.toLowerCase() === payload.flatNumber.trim().toLowerCase())) {
      throw demoError('This flat number already exists.', 400);
    }
    const apartment = { id: nextId(demoData.apartments), flatNumber: payload.flatNumber.trim(), block: payload.block.trim(), floor: Number(payload.floor) };
    demoData.apartments.push(apartment);
    saveDemoData();
    return clone(apartment);
  }
  if (/^\/api\/apartments\/\d+$/.test(path) && method === 'GET') {
    const apartment = demoData.apartments.find(item => item.id === Number(path.split('/')[3]));
    if (!apartment) throw demoError('Apartment not found.', 404);
    return clone(apartment);
  }

  if (path === '/api/residents' && method === 'GET') {
    return clone(demoData.residents.map(resident => {
      const apartment = demoData.apartments.find(item => item.id === resident.apartmentId);
      return { ...resident, flatNumber: apartment ? apartment.flatNumber : resident.flatNumber };
    }));
  }
  if (path === '/api/residents' && method === 'POST') {
    if (!payload.name || !payload.email || !payload.phone || !payload.apartmentId) throw demoError('Name, email, phone, and apartment are required.', 400);
    if (!/^\S+@\S+\.\S+$/.test(payload.email)) throw demoError('Please enter a valid email address.', 400);
    if (!/^\d{10}$/.test(payload.phone)) throw demoError('Phone number must contain exactly 10 digits.', 400);
    const apartment = demoData.apartments.find(item => item.id === Number(payload.apartmentId));
    if (!apartment) throw demoError('Apartment not found.', 404);
    const resident = { id: nextId(demoData.residents), name: payload.name.trim(), email: payload.email.trim(), phone: payload.phone.trim(), apartmentId: apartment.id, flatNumber: apartment.flatNumber };
    demoData.residents.push(resident);
    saveDemoData();
    return clone(resident);
  }

  if (path === '/api/bills' && method === 'GET') return clone(demoData.bills);
  if (path === '/api/bills/overdue' && method === 'GET') {
    const today = new Date().toISOString().split('T')[0];
    return clone(demoData.bills.filter(bill => !bill.paid && bill.dueDate < today));
  }
  if (path === '/api/bills/generate' && method === 'POST') {
    if (!/^\d{4}-\d{2}$/.test(payload.billingMonth) || Number(payload.amount) <= 0 || !payload.dueDate) {
      throw demoError('Billing month, amount, and due date are required.', 400);
    }
    const generated = [];
    demoData.apartments.forEach(apartment => {
      if (!demoData.bills.some(bill => bill.apartmentId === apartment.id && bill.billingMonth === payload.billingMonth)) {
        const bill = { id: nextId(demoData.bills), apartmentId: apartment.id, flatNumber: apartment.flatNumber, billingMonth: payload.billingMonth, amount: Number(payload.amount), dueDate: payload.dueDate, paid: false, paidDate: null };
        demoData.bills.push(bill);
        generated.push(bill);
      }
    });
    saveDemoData();
    return clone(generated);
  }
  if (/^\/api\/bills\/\d+\/pay$/.test(path) && method === 'POST') {
    const billId = Number(path.split('/')[3]);
    const bill = demoData.bills.find(item => item.id === billId);
    if (!bill) throw demoError('Bill not found.', 404);
    bill.paid = true;
    bill.paidDate = new Date().toISOString().split('T')[0];
    saveDemoData();
    return clone(bill);
  }

  // Local edit/delete support for demo records.
  const resourceMatch = path.match(/^\/api\/(staff|apartments|residents|requests|bills)\/(\d+)$/);
  if (resourceMatch) {
    const [, resource, idText] = resourceMatch;
    const id = Number(idText);
    const collection = demoData[resource];
    if (!collection) throw demoError('Unknown demo resource.', 404);
    const index = collection.findIndex(item => item.id === id);
    if (index === -1) throw demoError(`${resource.slice(0, -1)} not found.`, 404);

    if (method === 'DELETE') {
      const deleted = collection[index];
      collection.splice(index, 1);
      saveDemoData();
      return clone(deleted);
    }

    if (method === 'PUT') {
      collection[index] = { ...collection[index], ...payload, id };
      if (resource === 'apartments') {
        const flatNumber = collection[index].flatNumber;
        demoData.residents.forEach(resident => {
          if (resident.apartmentId === id) resident.flatNumber = flatNumber;
        });
        demoData.requests.forEach(request => {
          if (request.apartmentId === id) request.flatNumber = flatNumber;
        });
        demoData.bills.forEach(bill => {
          if (bill.apartmentId === id) bill.flatNumber = flatNumber;
        });
      }
      saveDemoData();
      return clone(collection[index]);
    }
  }

  throw demoError(`Unsupported demo operation: ${method} ${endpoint}`, 404);
}

// Navigation Tab Switcher
function initNavigation() {
  const navItems = document.querySelectorAll('.nav-item');
  navItems.forEach(item => {
    item.addEventListener('click', (e) => {
      e.preventDefault();
      const tab = item.dataset.tab;
      if (!tab) return;

      navItems.forEach(n => n.classList.remove('active'));
      item.classList.add('active');

      document.querySelectorAll('.page-view').forEach(view => {
        view.classList.remove('active');
      });

      const targetView = document.getElementById(`view-${tab}`);
      if (targetView) targetView.classList.add('active');

      state.activeTab = tab;
      handleTabLoaded(tab);
    });
  });
}

function handleTabLoaded(tab) {
  switch (tab) {
    case 'dashboard':
      loadDashboard();
      break;
    case 'requests':
      loadRequests();
      break;
    case 'staff':
      loadStaff();
      break;
    case 'apartments':
      loadApartmentsAndResidents();
      break;
    case 'billing':
      loadBills();
      break;
    case 'viva':
      break;
  }
}

// Data Fetchers
async function loadDashboard() {
  try {
    const summary = await apiRequest('/api/reports/summary');
    state.summary = summary;
    renderDashboardMetrics(summary);

    // Also load recent requests for quick view
    const reqs = await apiRequest('/api/requests');
    state.requests = reqs;
    renderRecentRequests(reqs.slice(-5).reverse());
  } catch (err) {
    const recentContainer = document.getElementById('recent-requests-table-body');
    if (recentContainer) {
      recentContainer.innerHTML = `<tr><td colspan="6" style="text-align: center; color: var(--priority-high); padding: 2rem;">Unable to load maintenance activity: ${escapeHtml(err.message)}</td></tr>`;
    }

    showToast('Failed to load dashboard: ' + err.message, 'error');
  }
}

function renderDashboardMetrics(s) {
  document.getElementById('stat-total-requests').textContent = s.totalRequests ?? 0;
  
  const openCount = s.requestsByStatus?.OPEN ?? 0;
  const inProgCount = (s.requestsByStatus?.ASSIGNED ?? 0) + (s.requestsByStatus?.IN_PROGRESS ?? 0);
  const resolvedCount = (s.requestsByStatus?.RESOLVED ?? 0) + (s.requestsByStatus?.CLOSED ?? 0);
  
  document.getElementById('stat-open-requests').textContent = openCount;
  document.getElementById('stat-progress-requests').textContent = inProgCount;
  document.getElementById('stat-resolved-requests').textContent = resolvedCount;

  // Average Rating
  const avg = Number(s.averageRating || 0).toFixed(1);
  document.getElementById('stat-avg-rating').textContent = avg > 0 ? `${avg} ★` : 'N/A';
  
  // Staff
  document.getElementById('stat-staff-avail').textContent = s.staffAvailable ?? 0;
  document.getElementById('stat-staff-busy').textContent = s.staffBusy ?? 0;

  // Bills
  document.getElementById('stat-bills-total').textContent = s.totalBills ?? 0;
  document.getElementById('stat-bills-unpaid').textContent = s.unpaidBills ?? 0;
  document.getElementById('stat-bills-outstanding').textContent = `₹${(s.outstandingAmount || 0).toLocaleString()}`;
}

function renderRecentRequests(recent) {
  const container = document.getElementById('recent-requests-table-body');
  if (!container) return;

  if (recent.length === 0) {
    container.innerHTML = `<tr><td colspan="6" style="text-align: center; color: var(--text-muted); padding: 2rem;">No recent maintenance requests. Click "Raise Request" to create one.</td></tr>`;
    return;
  }

  container.innerHTML = recent.map(req => `
    <tr>
      <td><span class="req-id">#${req.id}</span></td>
      <td><strong>${escapeHtml(req.title)}</strong></td>
      <td><span class="badge badge-category">${req.category}</span></td>
      <td>Flat ${escapeHtml(req.flatNumber || 'N/A')} (${escapeHtml(req.residentName || 'N/A')})</td>
      <td><span class="badge badge-${req.status.toLowerCase()}">${req.status}</span></td>
      <td>
        <button class="btn btn-secondary btn-sm" onclick="openHistoryModal(${req.id})">History</button>
      </td>
    </tr>
  `).join('');
}

async function loadRequests() {
  try {
    let url = '/api/requests';
    const params = new URLSearchParams();
    if (state.filters.status) params.append('status', state.filters.status);
    if (state.filters.category) params.append('category', state.filters.category);
    if (params.toString()) url += `?${params.toString()}`;

    const [reqs, staffList] = await Promise.all([
      apiRequest(url),
      apiRequest('/api/staff')
    ]);

    state.requests = reqs;
    state.staff = staffList;
    renderRequestsGrid(reqs);
  } catch (err) {
    showToast('Failed to load requests: ' + err.message, 'error');
  }
}

function renderRequestsGrid(reqs) {
  const container = document.getElementById('requests-grid-container');
  if (!container) return;

  let filtered = reqs;
  if (state.filters.search) {
    const q = state.filters.search.toLowerCase();
    filtered = filtered.filter(r => 
      r.title.toLowerCase().includes(q) || 
      (r.description && r.description.toLowerCase().includes(q)) ||
      (r.flatNumber && r.flatNumber.toLowerCase().includes(q)) ||
      (r.residentName && r.residentName.toLowerCase().includes(q))
    );
  }

  if (filtered.length === 0) {
    container.innerHTML = `
      <div style="grid-column: 1 / -1; text-align: center; padding: 3rem 1rem; color: var(--text-muted);">
        <p style="font-size: 1.1rem; margin-bottom: 0.5rem;">No maintenance requests found matching criteria.</p>
        <button class="btn btn-primary btn-sm" onclick="openRaiseRequestModal()">+ Raise New Request</button>
      </div>`;
    return;
  }

  container.innerHTML = filtered.map(req => {
    const priorityClass = `badge-${req.priority.toLowerCase()}`;
    const statusClass = `badge-${req.status.toLowerCase()}`;
    
    // Determine Available Action Buttons based on Status Machine
    let actionButtons = '';
    if (req.status === 'OPEN') {
      actionButtons += `<button class="btn btn-primary btn-sm" onclick="openAssignModal(${req.id}, '${req.category}')">Assign Staff</button>`;
    } else if (req.status === 'ASSIGNED') {
      actionButtons += `<button class="btn btn-success btn-sm" onclick="openStatusModal(${req.id}, 'IN_PROGRESS')">Start Work</button>`;
    } else if (req.status === 'IN_PROGRESS') {
      actionButtons += `<button class="btn btn-success btn-sm" onclick="openStatusModal(${req.id}, 'RESOLVED')">Mark Resolved</button>`;
    } else if (req.status === 'RESOLVED') {
      actionButtons += `<button class="btn btn-primary btn-sm" onclick="openFeedbackModal(${req.id})">Resident Feedback</button>`;
    } else if (req.status === 'CLOSED') {
      actionButtons += `<span class="req-rating-summary">★ ${req.rating || 5}/5 "${escapeHtml(req.feedback || 'Completed')}"</span>`;
    }

    actionButtons += `<button class="btn btn-secondary btn-sm" onclick="openHistoryModal(${req.id})">History</button>`;

    const staffInfo = req.staffName 
      ? `<div class="req-staff-box">
           <div class="staff-avatar-mini">${req.staffName[0]}</div>
           <div>Assigned: <strong>${escapeHtml(req.staffName)}</strong></div>
         </div>`
      : `<div class="req-staff-box req-staff-unassigned">
           <span>Unassigned</span>
         </div>`;

    return `
      <div class="request-card">
        <div class="req-header">
          <div>
            <span class="req-id">REQ #${req.id}</span>
            <h3 class="req-title">${escapeHtml(req.title)}</h3>
          </div>
          <span class="badge ${statusClass}">${req.status}</span>
        </div>

        <p class="req-desc">${escapeHtml(req.description || 'No description provided.')}</p>

        <div class="req-meta">
          <span class="badge badge-category">${req.category}</span>
          <span class="badge ${priorityClass}">Priority: ${req.priority}</span>
          <span class="req-location">
            Flat ${escapeHtml(req.flatNumber || 'N/A')} • ${escapeHtml(req.residentName || 'N/A')}
          </span>
        </div>

        ${staffInfo}

        <div class="req-actions">
          ${actionButtons}
        </div>
      </div>
    `;
  }).join('');
}

async function loadStaff() {
  try {
    const staffList = await apiRequest('/api/staff');
    state.staff = staffList;
    renderStaffGrid(staffList);
  } catch (err) {
    showToast('Failed to load staff roster: ' + err.message, 'error');
  }
}

function renderStaffGrid(staffList) {
  const container = document.getElementById('staff-grid-container');
  if (!container) return;

  container.innerHTML = staffList.map(s => {
    const isAvail = s.available;
    const availBadge = isAvail
      ? `<span class="badge badge-available">Available</span>`
      : `<span class="badge badge-busy">Busy</span>`;

    return `
      <div class="staff-card">
        <div class="staff-avatar-large">${s.name[0]}</div>
        <div class="staff-info">
          <div class="staff-info-top">
            <h4>${escapeHtml(s.name)}</h4>
            ${availBadge}
          </div>
          <p>${escapeHtml(s.phone)}</p>
          <div class="staff-info-bottom">
            <span class="badge badge-category">${s.skill}</span>
            <span class="mono-cell">ID #${s.id}</span>
          </div>
        </div>
      </div>
    `;
  }).join('');
}

async function loadApartmentsAndResidents() {
  try {
    const [apts, residents] = await Promise.all([
      apiRequest('/api/apartments'),
      apiRequest('/api/residents')
    ]);

    state.apartments = apts;
    state.residents = residents;

    // Render Apartments Grid
    const aptContainer = document.getElementById('apartments-grid-container');
    if (aptContainer) {
      aptContainer.innerHTML = apts.map(a => {
        const residentsInFlat = residents.filter(r => r.apartmentId === a.id);
        return `
          <div class="apartment-card">
            <div class="apartment-card-header">
              <h4 class="apartment-flat-title">Flat ${escapeHtml(a.flatNumber)}</h4>
              <span class="badge badge-category">Block ${escapeHtml(a.block)} • Floor ${a.floor}</span>
            </div>
            <p class="apartment-resident-count">
              Registered Residents: <strong>${residentsInFlat.length}</strong>
            </p>
            <div class="apartment-resident-list">
              ${residentsInFlat.map(r => `
                <div class="resident-chip">
                  <span>${escapeHtml(r.name)}</span>
                  <span class="resident-chip-phone">${escapeHtml(r.phone)}</span>
                </div>
              `).join('')}
            </div>
          </div>
        `;
      }).join('');
    }

    // Render Residents Table
    const resContainer = document.getElementById('residents-table-body');
    if (resContainer) {
      resContainer.innerHTML = residents.map(r => `
        <tr>
          <td><span class="req-id">#${r.id}</span></td>
          <td><strong>${escapeHtml(r.name)}</strong></td>
          <td>Flat ${escapeHtml(r.flatNumber || 'N/A')}</td>
          <td>${escapeHtml(r.email)}</td>
          <td>${escapeHtml(r.phone)}</td>
          <td>
            <button class="btn btn-secondary btn-sm" onclick="quickRaiseForResident(${r.id})">+ Request</button>
          </td>
        </tr>
      `).join('');
    }
  } catch (err) {
    showToast('Failed to load apartments: ' + err.message, 'error');
  }
}

async function loadBills() {
  try {
    const bills = await apiRequest('/api/bills');
    state.bills = bills;
    renderBillsTable(bills);
  } catch (err) {
    showToast('Failed to load bills: ' + err.message, 'error');
  }
}

function renderBillsTable(bills) {
  const container = document.getElementById('bills-table-body');
  if (!container) return;

  if (bills.length === 0) {
    container.innerHTML = `<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 2rem;">No bills generated yet. Click "Generate Monthly Bills" to create monthly maintenance dues.</td></tr>`;
    return;
  }

  container.innerHTML = bills.map(b => {
    const today = new Date().toISOString().split('T')[0];
    const isOverdue = !b.paid && b.dueDate && b.dueDate < today;

    const statusBadge = b.paid
      ? `<span class="badge badge-resolved">PAID (${b.paidDate || 'Yes'})</span>`
      : isOverdue
      ? `<span class="badge badge-high">OVERDUE</span>`
      : `<span class="badge badge-medium">UNPAID</span>`;

    const action = b.paid
      ? `<span style="font-size: 0.8rem; color: var(--status-resolved);">✓ Settled</span>`
      : `<button class="btn btn-success btn-sm" onclick="handlePayBill(${b.id})">Record Payment</button>`;

    return `
      <tr>
        <td><span class="req-id">BILL #${b.id}</span></td>
        <td><strong>Flat ${escapeHtml(b.flatNumber || 'N/A')}</strong></td>
        <td>${escapeHtml(billingMonth)}</td>
        <td class="amount-cell">₹${Number(b.amount).toLocaleString()}</td>
        <td class="mono-cell">${b.dueDate}</td>
        <td>${statusBadge}</td>
        <td>${action}</td>
      </tr>
    `;
  }).join('');
}

// Actions & Modal Handlers
async function openRaiseRequestModal() {
  // Populate Residents Dropdown
  const residentSelect = document.getElementById('modal-req-resident');
  if (residentSelect) {
    if (state.residents.length === 0) {
      state.residents = await apiRequest('/api/residents');
    }
    residentSelect.innerHTML = state.residents.map(r => `
      <option value="${r.id}">${escapeHtml(r.name)} (Flat ${escapeHtml(r.flatNumber || 'N/A')})</option>
    `).join('');
  }
  openModal('modal-raise-request');
}

function quickRaiseForResident(residentId) {
  openRaiseRequestModal().then(() => {
    const select = document.getElementById('modal-req-resident');
    if (select) select.value = residentId;
  });
}

async function handleRaiseRequestSubmit(e) {
  e.preventDefault();
  const title = document.getElementById('modal-req-title').value.trim();
  const description = document.getElementById('modal-req-desc').value.trim();
  const category = document.getElementById('modal-req-category').value;
  const priority = document.getElementById('modal-req-priority').value;
  const residentId = Number(document.getElementById('modal-req-resident').value);

  try {
    const payload = { title, description, category, priority, residentId };
    await apiRequest('/api/requests', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    showToast('Maintenance request raised successfully!', 'success');
    closeModal('modal-raise-request');
    e.target.reset();

    if (state.activeTab === 'requests') loadRequests();
    else if (state.activeTab === 'dashboard') loadDashboard();
  } catch (err) {
    showToast(err.message || 'Validation error while creating request', 'error');
  }
}

async function openAssignModal(requestId, category) {
  state.currentAssignRequestId = requestId;
  document.getElementById('assign-modal-req-id').textContent = requestId;
  document.getElementById('assign-modal-category').textContent = category;

  const staffSelect = document.getElementById('modal-assign-staff-select');
  try {
    const allStaff = await apiRequest('/api/staff');
    state.staff = allStaff;

    // Filter staff by category and sort available first
    staffSelect.innerHTML = allStaff.map(s => {
      const match = s.skill === category ? 'Skill Match' : 'Skill Mismatch';
      const status = s.available ? 'Available' : 'Busy';
      return `<option value="${s.id}">${escapeHtml(s.name)} — ${s.skill} (${status}) [${match}]</option>`;
    }).join('');

    openModal('modal-assign-staff');
  } catch (err) {
    showToast('Failed to load staff list: ' + err.message, 'error');
  }
}

async function handleAssignSubmit() {
  const staffId = document.getElementById('modal-assign-staff-select').value;
  const requestId = state.currentAssignRequestId;
  if (!staffId || !requestId) return;

  try {
    await apiRequest(`/api/requests/${requestId}/assign/${staffId}`, {
      method: 'PUT'
    });

    showToast(`Staff assigned to Request #${requestId}!`, 'success');
    closeModal('modal-assign-staff');
    loadRequests();
  } catch (err) {
    showToast(err.message || 'Failed to assign staff', 'error');
  }
}

function openStatusModal(requestId, nextStatus) {
  state.currentStatusRequestId = requestId;
  document.getElementById('status-modal-req-id').textContent = requestId;
  document.getElementById('status-modal-target-status').textContent = nextStatus;
  document.getElementById('modal-status-remark').value = nextStatus === 'IN_PROGRESS' ? 'Started work' : 'Completed maintenance work';
  
  const submitBtn = document.getElementById('status-modal-submit-btn');
  submitBtn.onclick = () => handleStatusSubmit(requestId, nextStatus);
  
  openModal('modal-status-update');
}

async function handleStatusSubmit(requestId, status) {
  const remark = document.getElementById('modal-status-remark').value.trim();

  try {
    await apiRequest(`/api/requests/${requestId}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, remark })
    });

    showToast(`Request #${requestId} transitioned to ${status}!`, 'success');
    closeModal('modal-status-update');
    loadRequests();
  } catch (err) {
    showToast(err.message || 'Status transition failed', 'error');
  }
}

function openFeedbackModal(requestId) {
  state.currentFeedbackRequestId = requestId;
  state.feedbackRating = 5;
  document.getElementById('feedback-modal-req-id').textContent = requestId;
  document.getElementById('modal-feedback-text').value = '';
  updateStarDisplay(5);
  openModal('modal-feedback');
}

function initStarRating() {
  const stars = document.querySelectorAll('#star-container .star');
  stars.forEach(star => {
    star.addEventListener('click', () => {
      const val = Number(star.dataset.value);
      state.feedbackRating = val;
      updateStarDisplay(val);
    });
  });
}

function updateStarDisplay(rating) {
  const stars = document.querySelectorAll('#star-container .star');
  stars.forEach(star => {
    const val = Number(star.dataset.value);
    if (val <= rating) star.classList.add('active');
    else star.classList.remove('active');
  });
}

async function handleFeedbackSubmit() {
  const requestId = state.currentFeedbackRequestId;
  const rating = state.feedbackRating;
  const feedback = document.getElementById('modal-feedback-text').value.trim() || 'Work completed to satisfaction';

  try {
    await apiRequest(`/api/requests/${requestId}/feedback`, {
      method: 'POST',
      body: JSON.stringify({ rating, feedback })
    });

    showToast(`Feedback submitted! Request #${requestId} is now CLOSED.`, 'success');
    closeModal('modal-feedback');
    loadRequests();
  } catch (err) {
    showToast(err.message || 'Failed to submit feedback', 'error');
  }
}

async function openHistoryModal(requestId) {
  document.getElementById('history-modal-req-id').textContent = requestId;
  const timelineContainer = document.getElementById('history-timeline-container');
  timelineContainer.innerHTML = `<div style="text-align: center; color: var(--text-muted); padding: 1.5rem;">Loading audit history...</div>`;
  openModal('modal-history');

  try {
    const history = await apiRequest(`/api/requests/${requestId}/history`);
    if (history.length === 0) {
      timelineContainer.innerHTML = `<div style="text-align: center; color: var(--text-muted); padding: 1.5rem;">No history records found.</div>`;
      return;
    }

    timelineContainer.innerHTML = `
      <div class="timeline">
        ${history.map(item => `
          <div class="timeline-item">
            <div class="timeline-point"></div>
            <div class="timeline-content">
              <div class="timeline-header">
                <span class="badge badge-${item.status.toLowerCase()}">${item.status}</span>
                <span class="timeline-date">${item.updatedAt ? item.updatedAt.replace('T', ' ').slice(0, 19) : ''}</span>
              </div>
              <p class="timeline-remark">${escapeHtml(item.remark || 'Status changed')}</p>
            </div>
          </div>
        `).join('')}
      </div>
    `;
  } catch (err) {
    timelineContainer.innerHTML = `<div style="color: var(--priority-high); text-align: center; padding: 1rem;">Failed to load audit history: ${err.message}</div>`;
  }
}

function openGenerateBillsModal() {
  // Set default current month (YYYY-MM) and end-of-month due date
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  
  document.getElementById('modal-bill-month').value = `${year}-${month}`;
  document.getElementById('modal-bill-amount').value = 2500;
  
  const lastDay = new Date(year, now.getMonth() + 1, 0).getDate();
  document.getElementById('modal-bill-due').value = `${year}-${month}-${lastDay}`;
  
  openModal('modal-generate-bills');
}

async function handleGenerateBillsSubmit(e) {
  e.preventDefault();
  const billingMonth = document.getElementById('modal-bill-month').value;
  const amount = Number(document.getElementById('modal-bill-amount').value);
  const dueDate = document.getElementById('modal-bill-due').value;

  try {
    const bills = await apiRequest('/api/bills/generate', {
      method: 'POST',
      body: JSON.stringify({ billingMonth, amount, dueDate })
    });

    showToast(`Generated bills for ${bills.length} apartments!`, 'success');
    closeModal('modal-generate-bills');
    if (state.activeTab === 'billing') loadBills();
    else if (state.activeTab === 'dashboard') loadDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to generate bills', 'error');
  }
}

async function handlePayBill(billId) {
  try {
    const updated = await apiRequest(`/api/bills/${billId}/pay`, {
      method: 'POST'
    });

    showToast(`Bill #${billId} for Flat ${updated.flatNumber} marked as PAID!`, 'success');
    loadBills();
  } catch (err) {
    showToast(err.message || 'Payment recording failed', 'error');
  }
}

// Viva Error Case Runner
async function runVivaDemo(caseNumber) {
  const outputEl = document.getElementById(`viva-output-${caseNumber}`);
  if (!outputEl) return;
  outputEl.textContent = 'Executing test against live API...';

  try {
    switch (caseNumber) {
      case 1: {
        // Skip status (OPEN -> RESOLVED)
        // 1. Create a fresh request
        const fresh = await apiRequest('/api/requests', {
          method: 'POST',
          body: JSON.stringify({ title: 'Viva Test 1', category: 'PLUMBING', priority: 'LOW', residentId: 1 })
        });
        // 2. Try illegal transition straight to RESOLVED
        await apiRequest(`/api/requests/${fresh.id}/status`, {
          method: 'PUT',
          body: JSON.stringify({ status: 'RESOLVED', remark: 'illegal skip' })
        });
        outputEl.textContent = 'Unexpected success (Expected 400 Bad Request)';
        break;
      }
      case 2: {
        // Skill mismatch (Assign Electrician to Plumbing)
        const fresh = await apiRequest('/api/requests', {
          method: 'POST',
          body: JSON.stringify({ title: 'Viva Test 2', category: 'PLUMBING', priority: 'LOW', residentId: 1 })
        });
        // Staff 2 is Suresh (ELECTRICAL)
        await apiRequest(`/api/requests/${fresh.id}/assign/2`, {
          method: 'PUT'
        });
        outputEl.textContent = 'Unexpected success (Expected 400 Bad Request)';
        break;
      }
      case 3: {
        // Busy staff assignment
        const reqA = await apiRequest('/api/requests', {
          method: 'POST',
          body: JSON.stringify({ title: 'Req A', category: 'PLUMBING', priority: 'LOW', residentId: 1 })
        });
        // Assign Staff 1 (Ravi) to reqA
        await apiRequest(`/api/requests/${reqA.id}/assign/1`, { method: 'PUT' });

        // Create Req B and try assigning busy Staff 1 again
        const reqB = await apiRequest('/api/requests', {
          method: 'POST',
          body: JSON.stringify({ title: 'Req B', category: 'PLUMBING', priority: 'LOW', residentId: 1 })
        });
        await apiRequest(`/api/requests/${reqB.id}/assign/1`, { method: 'PUT' });
        outputEl.textContent = 'Unexpected success (Expected 400 Bad Request)';
        break;
      }
      case 4: {
        // Validation missing fields
        await apiRequest('/api/requests', {
          method: 'POST',
          body: JSON.stringify({})
        });
        outputEl.textContent = 'Unexpected success (Expected 400 Bad Request)';
        break;
      }
      case 5: {
        // Unknown ID
        await apiRequest('/api/apartments/9999');
        outputEl.textContent = 'Unexpected success (Expected 404 Not Found)';
        break;
      }
    }
  } catch (err) {
    const errorJson = err.data || { error: err.message, status: err.status };
    outputEl.textContent = JSON.stringify(errorJson, null, 2);
    showToast(`Test Case ${caseNumber} passed! Caught expected ${err.status} error.`, 'success');
  }
}

// Modal Helpers
function openModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.add('active');
}

function closeModal(id) {
  const modal = document.getElementById(id);
  if (modal) modal.classList.remove('active');
}

// Filter listeners
function initFilters() {
  const statusFilter = document.getElementById('filter-req-status');
  if (statusFilter) {
    statusFilter.addEventListener('change', (e) => {
      state.filters.status = e.target.value;
      loadRequests();
    });
  }

  const catFilter = document.getElementById('filter-req-category');
  if (catFilter) {
    catFilter.addEventListener('change', (e) => {
      state.filters.category = e.target.value;
      loadRequests();
    });
  }

  const searchFilter = document.getElementById('filter-req-search');
  if (searchFilter) {
    searchFilter.addEventListener('input', (e) => {
      state.filters.search = e.target.value.trim();
      renderRequestsGrid(state.requests);
    });
  }
}

// Staff & Unit Management
function openAddStaffModal() {
  const form = document.getElementById('form-add-staff');
  if (form) form.reset();
  openModal('modal-add-staff');
}

async function handleAddStaffSubmit(e) {
  e.preventDefault();
  const name = document.getElementById('modal-staff-name').value.trim();
  const phone = document.getElementById('modal-staff-phone').value.trim();
  const skill = document.getElementById('modal-staff-skill').value;

  try {
    const newStaff = await apiRequest('/api/staff', {
      method: 'POST',
      body: JSON.stringify({ name, phone, skill })
    });
    showToast(`Technician '${newStaff.name}' added successfully!`, 'success');
    closeModal('modal-add-staff');
    loadStaff();
    loadDashboard();
  } catch (err) {
    showToast(err.message || 'Failed to add staff member', 'error');
  }
}

function openAddApartmentModal() {
  const form = document.getElementById('form-add-apartment');
  if (form) form.reset();
  openModal('modal-add-apartment');
}

async function handleAddApartmentSubmit(e) {
  e.preventDefault();
  const flatNumber = document.getElementById('modal-apt-flat').value.trim();
  const block = document.getElementById('modal-apt-block').value.trim();
  const floor = Number(document.getElementById('modal-apt-floor').value);

  try {
    const apt = await apiRequest('/api/apartments', {
      method: 'POST',
      body: JSON.stringify({ flatNumber, block, floor })
    });
    showToast(`Apartment Unit '${apt.flatNumber}' created successfully!`, 'success');
    closeModal('modal-add-apartment');
    loadApartmentsAndResidents();
  } catch (err) {
    showToast(err.message || 'Failed to create apartment unit', 'error');
  }
}

async function openAddResidentModal() {
  const select = document.getElementById('modal-res-apartment');
  if (select) {
    if (state.apartments.length === 0) {
      state.apartments = await apiRequest('/api/apartments');
    }
    select.innerHTML = state.apartments.map(a => `
      <option value="${a.id}">Flat ${escapeHtml(a.flatNumber)} (Block ${escapeHtml(a.block)}, Floor ${a.floor})</option>
    `).join('');
  }
  const form = document.getElementById('form-add-resident');
  if (form) form.reset();
  openModal('modal-add-resident');
}

async function handleAddResidentSubmit(e) {
  e.preventDefault();
  const apartmentId = Number(document.getElementById('modal-res-apartment').value);
  const name = document.getElementById('modal-res-name').value.trim();
  const email = document.getElementById('modal-res-email').value.trim();
  const phone = document.getElementById('modal-res-phone').value.trim();

  try {
    const resident = await apiRequest('/api/residents', {
      method: 'POST',
      body: JSON.stringify({ name, email, phone, apartmentId })
    });
    showToast(`Resident '${resident.name}' registered to Flat ${resident.flatNumber}!`, 'success');
    closeModal('modal-add-resident');
    loadApartmentsAndResidents();
  } catch (err) {
    showToast(err.message || 'Failed to register resident', 'error');
  }
}

let overdueOnly = false;
async function toggleOverdueBills() {
  overdueOnly = !overdueOnly;
  const btn = document.getElementById('btn-toggle-overdue');
  if (btn) {
    btn.textContent = overdueOnly ? 'Show All Bills' : 'Filter Overdue';
    btn.className = overdueOnly ? 'btn btn-primary btn-sm' : 'btn btn-secondary btn-sm';
  }

  try {
    const url = overdueOnly ? '/api/bills/overdue' : '/api/bills';
    const bills = await apiRequest(url);
    state.bills = bills;
    renderBillsTable(bills);
    showToast(overdueOnly ? `Showing ${bills.length} overdue bills` : 'Showing all bills', 'info');
  } catch (err) {
    showToast('Failed to load bills: ' + err.message, 'error');
  }
}

// Initialization on DOM Load
document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  initStarRating();
  initFilters();

  // Attach modal form handlers
  const raiseForm = document.getElementById('form-raise-request');
  if (raiseForm) raiseForm.addEventListener('submit', handleRaiseRequestSubmit);

  const billForm = document.getElementById('form-generate-bills');
  if (billForm) billForm.addEventListener('submit', handleGenerateBillsSubmit);

  const staffForm = document.getElementById('form-add-staff');
  if (staffForm) staffForm.addEventListener('submit', handleAddStaffSubmit);

  const aptForm = document.getElementById('form-add-apartment');
  if (aptForm) aptForm.addEventListener('submit', handleAddApartmentSubmit);

  const resForm = document.getElementById('form-add-resident');
  if (resForm) resForm.addEventListener('submit', handleAddResidentSubmit);

  // Close modals on backdrop click
  document.querySelectorAll('.modal-backdrop').forEach(modal => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) closeModal(modal.id);
    });
  });

  // Initial load
  loadDashboard();
});
