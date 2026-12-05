// Page actions for payments, claims, profile and security.
async function startPage(page) {
    const roles = ['security-dashboard', 'customers'].includes(page) ? ['ADMIN'] : null;
    const user = await requireAuth(roles);
    if (!user) return;
    const titles = { payment: 'Pay Premium', 'payment-history': 'Payment History', 'submit-claim': 'Submit Claim', claims: user.role === 'ADMIN' ? 'Claims Management' : 'My Claims', 'claim-details': 'Claim Details', 'security-dashboard': 'Security Dashboard', profile: 'My Profile' };
    renderSidebarLayout(user, page, titles[page]);
    try {
        if (page === 'payment') await paymentPage();
        if (page === 'payment-history') await paymentHistoryPage();
        if (page === 'submit-claim') await submitClaimPage();
        if (page === 'claims') await claimsPage(user);
        if (page === 'claim-details') await claimDetailsPage(user);
        if (page === 'security-dashboard') await securityPage();
        if (page === 'profile') await profilePage(user);
        if (page === 'customers') await customersPage();
    } catch (err) { showAlert('alert-box', err.message); }
}

let customerRows = [];
async function customersPage() {
    await loadCustomers();
    document.getElementById('customer-form').addEventListener('submit', saveCustomer);
}
async function loadCustomers() {
    customerRows = await apiFetch('/api/customers');
    document.getElementById('customer-rows').innerHTML = customerRows.map(c => `<tr><td>${escapeHtml(c.fullName)}</td><td>${escapeHtml(c.username)}</td><td>${escapeHtml(c.email)}</td><td>${escapeHtml(c.phone)}</td><td>${c.active ? statusBadge('ACTIVE') : statusBadge('INACTIVE')}</td><td><button class="btn btn-sm btn-outline-navy" onclick="editCustomer(${c.customerId})">Edit</button> ${c.active ? `<button class="btn btn-sm btn-outline-danger" onclick="deactivateCustomer(${c.customerId})">Deactivate</button>` : ''}</td></tr>`).join('') || '<tr><td colspan="6" class="text-muted">No customers found.</td></tr>';
}
function openCustomerForm(customer = null) {
    const form = document.getElementById('customer-form');
    form.reset();
    document.getElementById('customerId').value = customer?.customerId || '';
    document.getElementById('customer-form-title').textContent = customer ? `Edit ${customer.username}` : 'Add customer';
    document.querySelectorAll('.create-only').forEach(el => el.classList.toggle('d-none', !!customer));
    ['fullName','email','phone','address','dateOfBirth','idProofNumber'].forEach(k => document.getElementById(k).value = customer?.[k] || '');
    document.getElementById('form-error').innerHTML = '';
    bootstrap.Modal.getOrCreateInstance(document.getElementById('customer-modal')).show();
}
function editCustomer(id) { openCustomerForm(customerRows.find(c => c.customerId === id)); }
async function saveCustomer(e) {
    e.preventDefault();
    const id = document.getElementById('customerId').value;
    const body = {};
    ['fullName','email','phone','address','dateOfBirth','idProofNumber'].forEach(k => body[k] = document.getElementById(k).value || null);
    try {
        if (id) await apiFetch(`/api/customers/${id}`, { method: 'PUT', body: JSON.stringify(body) });
        else {
            body.username = document.getElementById('username').value.trim();
            body.password = document.getElementById('password').value;
            await apiFetch('/api/customers', { method: 'POST', body: JSON.stringify(body) });
        }
        bootstrap.Modal.getOrCreateInstance(document.getElementById('customer-modal')).hide();
        showAlert('alert-box', id ? 'Customer updated.' : 'Customer account created.', 'success');
        await loadCustomers();
    } catch (err) { showAlert('form-error', err.message); }
}
async function deactivateCustomer(id) {
    if (!confirm('Deactivate this customer account? They will no longer be able to log in.')) return;
    try { await apiFetch(`/api/customers/${id}`, { method: 'DELETE' }); showAlert('alert-box', 'Customer deactivated.', 'success'); await loadCustomers(); }
    catch (err) { showAlert('alert-box', err.message); }
}

async function paymentPage() {
    const policies = await apiFetch('/api/policies');
    const eligible = policies.filter(p => ['PENDING', 'ACTIVE'].includes(p.policyStatus));
    document.getElementById('policyId').innerHTML = eligible.map(p => `<option value="${p.policyId}">${escapeHtml(p.policyNumber)} — ${escapeHtml(p.productName)} (${p.policyStatus}) · ${formatINR(p.premiumAmount)}</option>`).join('') || '<option value="">No payable policies</option>';
    if (new URLSearchParams(location.search).has('policyId')) document.getElementById('policyId').value = new URLSearchParams(location.search).get('policyId');
    document.getElementById('payment-form').addEventListener('submit', async e => {
        e.preventDefault();
        try {
            const payment = await apiFetch('/api/payments', { method: 'POST', body: JSON.stringify({ policyId: Number(document.getElementById('policyId').value), paymentMethod: document.getElementById('paymentMethod').value, simulateFailure: false }) });
            document.getElementById('result').innerHTML = `<div class="alert alert-${payment.paymentStatus === 'SUCCESS' ? 'success' : 'warning'}">Payment ${escapeHtml(payment.paymentStatus)} · ${escapeHtml(payment.transactionRef)} · ${formatINR(payment.amount)}</div>`;
        } catch (err) { showAlert('alert-box', err.message); }
    });
}

async function paymentHistoryPage() {
    const items = await apiFetch('/api/payments');
    document.getElementById('rows').innerHTML = items.map(p => `<tr><td>${escapeHtml(p.transactionRef)}</td><td>${escapeHtml(p.policyNumber)}</td><td>${formatINR(p.amount)}</td><td>${escapeHtml(p.paymentMethod)}</td><td>${statusBadge(p.paymentStatus)}</td><td>${formatDateTime(p.transactionDate)}</td><td><button class="btn btn-sm btn-outline-navy" onclick="showReceipt(${p.paymentId})">Receipt</button></td></tr>`).join('') || '<tr><td colspan="7" class="text-muted">No payments recorded.</td></tr>';
}
async function showReceipt(id) {
    try { const r = await apiFetch(`/api/payments/${id}/receipt`); alert(`Receipt ${r.receiptNumber}\nTransaction: ${r.transactionRef}\nPolicy: ${r.policyNumber}\nProduct: ${r.productName}\nAmount: ${formatINR(r.amount)}\nStatus: ${r.paymentStatus}\nDate: ${formatDateTime(r.transactionDate)}`); }
    catch (e) { showAlert('alert-box', e.message); }
}

async function submitClaimPage() {
    const policies = await apiFetch('/api/policies');
    const active = policies.filter(p => p.policyStatus === 'ACTIVE');
    const policyById = new Map(active.map(p => [String(p.policyId), p]));
    const incidentDateInput = document.getElementById('incidentDate');
    if (incidentDateInput) incidentDateInput.max = new Date().toISOString().slice(0, 10);
    document.getElementById('policyId').innerHTML = active.map(p => `<option value="${p.policyId}">${escapeHtml(p.policyNumber)} — ${escapeHtml(p.productName)} (cover ${formatINR(p.coverageAmount)})</option>`).join('') || '<option value="">No active policies</option>';
    document.getElementById('claim-form').addEventListener('submit', async e => {
        e.preventDefault();
        const requestedAmount = Number(document.getElementById('requestedAmount').value);
        const selectedPolicy = policyById.get(document.getElementById('policyId').value);
        const file = document.getElementById('documentFile')?.files[0];
        if (!selectedPolicy) return showAlert('alert-box', 'Choose an active policy.');
        if (!(requestedAmount > 0) || requestedAmount > Number(selectedPolicy.coverageAmount)) return showAlert('alert-box', `Claim amount must be positive and cannot exceed eligible coverage (${formatINR(selectedPolicy.coverageAmount)}).`);
        if (file && (file.size > 5 * 1024 * 1024 || !/\.(pdf|jpe?g|png)$/i.test(file.name))) return showAlert('alert-box', 'Choose a PDF, JPG, JPEG or PNG file up to 5 MB.');
        try {
            const claim = await apiFetch('/api/claims', { method: 'POST', body: JSON.stringify({ policyId: Number(document.getElementById('policyId').value), incidentDate: document.getElementById('incidentDate').value, incidentDescription: document.getElementById('incidentDescription').value.trim(), requestedAmount: Number(document.getElementById('requestedAmount').value) }) });
            showAlert('alert-box', `Claim ${claim.claimNumber} submitted.`, 'success');
            if (document.getElementById('documentFile')?.files[0]) {
                const data = new FormData(); data.append('file', document.getElementById('documentFile').files[0]);
                await apiFetch(`/api/claims/${claim.claimId}/documents`, { method: 'POST', body: data });
            }
            e.target.reset();
        } catch (err) { showAlert('alert-box', err.message); }
    });
}

async function claimsPage(user) {
    const claims = await apiFetch('/api/claims');
    document.getElementById('rows').innerHTML = claims.map(c => `<tr><td>${escapeHtml(c.claimNumber)}</td><td>${escapeHtml(c.customerName)}</td><td>${escapeHtml(c.policyNumber)}</td><td>${escapeHtml(c.incidentDate)}</td><td>${formatINR(c.requestedAmount)}</td><td>${statusBadge(c.claimStatus)}</td><td><a class="btn btn-sm btn-outline-navy" href="/claim-details.html?id=${c.claimId}">Review</a></td></tr>`).join('') || '<tr><td colspan="7" class="text-muted">No claims found.</td></tr>';
}

async function claimDetailsPage(user) {
    const id = new URLSearchParams(location.search).get('id');
    if (!id) throw new Error('Claim ID is missing. Open a claim from the claims list.');
    const c = await apiFetch(`/api/claims/${id}`);
    document.getElementById('details').innerHTML = `<div class="card card-clean"><div class="card-header d-flex justify-content-between">${escapeHtml(c.claimNumber)} ${statusBadge(c.claimStatus)}</div><div class="card-body"><dl class="row"><dt class="col-sm-3">Customer</dt><dd class="col-sm-9">${escapeHtml(c.customerName)}</dd><dt class="col-sm-3">Policy</dt><dd class="col-sm-9">${escapeHtml(c.policyNumber)} — ${escapeHtml(c.productName)}</dd><dt class="col-sm-3">Incident date</dt><dd class="col-sm-9">${escapeHtml(c.incidentDate)}</dd><dt class="col-sm-3">Description</dt><dd class="col-sm-9">${escapeHtml(c.incidentDescription)}</dd><dt class="col-sm-3">Requested</dt><dd class="col-sm-9">${formatINR(c.requestedAmount)}</dd><dt class="col-sm-3">Settlement</dt><dd class="col-sm-9">${c.settlementAmount == null ? '—' : formatINR(c.settlementAmount)}</dd><dt class="col-sm-3">Reason</dt><dd class="col-sm-9">${escapeHtml(c.rejectionReason || '—')}</dd></dl><h6>Documents</h6><ul>${(c.documents || []).map(d => `<li>${escapeHtml(d.originalFilename)} (${Math.ceil(d.fileSize / 1024)} KB) <button class="btn btn-sm btn-link" onclick="downloadClaimDoc(${c.claimId},${d.documentId})">Download</button></li>`).join('') || '<li>None</li>'}</ul>${user.role === 'ADMIN' ? `<div class="d-flex flex-wrap gap-2 mt-3">${c.claimStatus === 'SUBMITTED' ? `<button class="btn btn-outline-navy" onclick="claimAction(${c.claimId},'review')">Mark under review</button>` : ''}${['SUBMITTED','UNDER_REVIEW'].includes(c.claimStatus) ? `<form class="d-flex gap-2" onsubmit="approveClaimForm(event,${c.claimId})"><input name="amount" type="number" min="1" step="0.01" class="form-control" placeholder="Settlement amount" required><button class="btn btn-success">Approve</button></form><form class="d-flex gap-2" onsubmit="rejectClaimForm(event,${c.claimId})"><input name="reason" class="form-control" placeholder="Rejection reason" required><button class="btn btn-danger">Reject</button></form>` : ''}${c.claimStatus === 'APPROVED' ? `<button class="btn btn-primary" onclick="claimAction(${c.claimId},'settle')">Mark settled</button>` : ''}</div>` : ''}</div></div>`;
}
async function claimAction(id, action) { try { await apiFetch(`/api/claims/${id}/${action}`, { method: 'PUT' }); location.reload(); } catch(e) { showAlert('alert-box', e.message); } }
async function approveClaimForm(e,id) { e.preventDefault(); try { await apiFetch(`/api/claims/${id}/approve`, { method:'PUT', body:JSON.stringify({settlementAmount:Number(e.target.amount.value)}) }); location.reload(); } catch(err) { showAlert('alert-box',err.message); } }
async function rejectClaimForm(e,id) { e.preventDefault(); try { await apiFetch(`/api/claims/${id}/reject`, { method:'PUT', body:JSON.stringify({rejectionReason:e.target.reason.value}) }); location.reload(); } catch(err) { showAlert('alert-box',err.message); } }
async function downloadClaimDoc(claimId, docId) { try { const response = await fetch(`/api/claims/${claimId}/documents/${docId}`, {credentials:'same-origin'}); if(!response.ok) throw new Error('Document download failed.'); const blob=await response.blob(); const a=document.createElement('a'); a.href=URL.createObjectURL(blob); a.download='claim-document'; a.click(); URL.revokeObjectURL(a.href); } catch(e) { showAlert('alert-box',e.message); } }

async function securityPage() {
    const d = await apiFetch('/api/security/dashboard');
    const stats = [['Failed logins',d.totalFailedLogins],['Successful logins',d.totalSuccessfulLogins],['Suspicious activity',d.suspiciousActivities],['Unauthorized access',d.unauthorizedAccessAttempts],['Uninvestigated events',d.uninvestigatedEvents],['High severity',d.highSeverityEvents]];
    document.getElementById('summary').innerHTML = stats.map(([label,value])=>`<div class="col-6 col-lg-4"><div class="stat-card"><div class="stat-label">${label}</div><div class="stat-value">${value}</div></div></div>`).join('');
    document.getElementById('events').innerHTML = d.recentEvents.map(e=>`<tr><td>${formatDateTime(e.createdAt)}</td><td>${escapeHtml(e.eventType)}</td><td>${escapeHtml(e.username || '—')}</td><td>${statusBadge(e.severity)}</td><td>${escapeHtml(e.details)}</td><td>${e.investigated ? 'Investigated' : `<button class="btn btn-sm btn-outline-navy" onclick="investigateEvent(${e.eventId})">Investigate</button>`}</td></tr>`).join('') || '<tr><td colspan="6">No events recorded.</td></tr>';
    document.getElementById('locked').innerHTML = d.lockedUsers.map(u=>`<tr><td>${escapeHtml(u.username)}</td><td>${escapeHtml(u.email)}</td><td>${u.failedAttempts}</td><td>${formatDateTime(u.lockUntil)}</td><td><button class="btn btn-sm btn-outline-navy" onclick="unlockAccount(${u.userId})">Unlock</button></td></tr>`).join('') || '<tr><td colspan="5">No locked accounts.</td></tr>';
}
async function investigateEvent(id) { try { await apiFetch(`/api/security/events/${id}/investigate`,{method:'PUT'}); location.reload(); } catch(e) { showAlert('alert-box',e.message); } }
async function unlockAccount(id) { try { await apiFetch(`/api/security/users/${id}/unlock`,{method:'PUT'}); location.reload(); } catch(e) { showAlert('alert-box',e.message); } }

async function profilePage(user) {
    if (user.role === 'ADMIN') {
        document.getElementById('profile-form').innerHTML = `<div class="col-md-4"><label class="form-label">Username</label><input class="form-control" value="${escapeHtml(user.username)}" readonly></div><div class="col-md-4"><label class="form-label">Email</label><input class="form-control" value="${escapeHtml(user.email)}" readonly></div><div class="col-md-4"><label class="form-label">Role</label><input class="form-control" value="${escapeHtml(user.role)}" readonly></div><div class="col-md-12"><p class="text-muted mb-0">Administrator account profile editing is not provided by the current backend API.</p></div>`;
        return;
    }
    const c = await apiFetch('/api/customers/me');
    ['fullName','email','phone','address','dateOfBirth','idProofNumber'].forEach(k=>document.getElementById(k).value=c[k] || '');
    document.getElementById('profile-form').addEventListener('submit',async e=>{ e.preventDefault(); const body={}; ['fullName','email','phone','address','dateOfBirth','idProofNumber'].forEach(k=>body[k]=document.getElementById(k).value || null); try { await apiFetch('/api/customers/me',{method:'PUT',body:JSON.stringify(body)}); showAlert('alert-box','Profile updated.','success'); } catch(err) { showAlert('alert-box',err.message); } });
}
