// Shared API client, session guard, and sidebar navigation helpers

async function apiFetch(url, options = {}) {
    const config = {
        credentials: 'same-origin',
        headers: { ...(options.headers || {}) },
        ...options
    };
    if (config.body && !(config.body instanceof FormData) && !config.headers['Content-Type']) {
        config.headers['Content-Type'] = 'application/json';
    }

    const response = await fetch(url, config);
    const contentType = response.headers.get('content-type') || '';
    let data = null;
    if (contentType.includes('application/json')) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {
        const msg = (data && data.message) ? data.message : (`Request failed with status ${response.status}`);
        const err = new Error(msg);
        err.status = response.status;
        err.data = data;
        throw err;
    }
    return data;
}

async function getCurrentUser() {
    try {
        const user = await apiFetch('/api/auth/me');
        return user && user.authenticated ? user : null;
    } catch {
        return null;
    }
}

async function requireAuth(allowedRoles = null) {
    const user = await getCurrentUser();
    if (!user) {
        window.location.href = '/login.html';
        return null;
    }
    if (allowedRoles && !allowedRoles.includes(user.role)) {
        window.location.href = user.role === 'ADMIN' ? '/admin-dashboard.html' : '/customer-dashboard.html';
        return null;
    }
    return user;
}

async function logoutUser() {
    try {
        await apiFetch('/api/auth/logout', { method: 'POST' });
    } finally {
        window.location.href = '/login.html';
    }
}

function renderSidebarLayout(user, activeKey, pageTitle) {
    const isAdmin = user.role === 'ADMIN';
    const navItems = isAdmin ? [
        { key: 'admin-dashboard', label: 'Admin Dashboard', href: '/admin-dashboard.html' },
        { key: 'customers', label: 'Customers', href: '/customers.html' },
        { key: 'products', label: 'Insurance Products', href: '/products.html' },
        { key: 'product-form', label: 'Add / Edit Product', href: '/product-form.html' },
        { key: 'policy-details', label: 'All Policies', href: '/policy-details.html' },
        { key: 'claims', label: 'Claims Management', href: '/claims.html' },
        { key: 'payment-history', label: 'Payments Ledger', href: '/payment-history.html' },
        { key: 'security-dashboard', label: 'Security Dashboard', href: '/security-dashboard.html' },
        { key: 'profile', label: 'My Profile', href: '/profile.html' }
    ] : [
        { key: 'customer-dashboard', label: 'Customer Dashboard', href: '/customer-dashboard.html' },
        { key: 'products', label: 'Browse Products', href: '/products.html' },
        { key: 'purchase-policy', label: 'Purchase Policy', href: '/purchase-policy.html' },
        { key: 'policy-details', label: 'My Policies', href: '/policy-details.html' },
        { key: 'payment', label: 'Pay Premium', href: '/payment.html' },
        { key: 'payment-history', label: 'Payment History', href: '/payment-history.html' },
        { key: 'submit-claim', label: 'Submit Claim', href: '/submit-claim.html' },
        { key: 'claims', label: 'My Claims', href: '/claims.html' },
        { key: 'profile', label: 'My Profile', href: '/profile.html' }
    ];

    const sidebarEl = document.getElementById('sidebar-container');
    if (sidebarEl) {
        sidebarEl.innerHTML = `
            <div class="sidebar-brand">
                <h5>BMSCE Insurance</h5>
                <small>${isAdmin ? 'Administrator Portal' : 'Customer Portal'}</small>
            </div>
            <nav class="nav flex-column py-2 flex-grow-1">
                ${navItems.map(item => `
                    <a class="nav-link ${item.key === activeKey ? 'active' : ''}" href="${item.href}">
                        ${item.label}
                    </a>
                `).join('')}
            </nav>
            <div class="p-3 border-top border-secondary">
                <div class="small text-light mb-2">Signed in as <strong>${escapeHtml(user.username)}</strong></div>
                <button class="btn btn-sm btn-outline-light w-100" onclick="logoutUser()">Logout</button>
            </div>
        `;
    }

    const topbarTitle = document.getElementById('topbar-title');
    if (topbarTitle) {
        topbarTitle.textContent = pageTitle;
    }
    const topbarUser = document.getElementById('topbar-user');
    if (topbarUser) {
        topbarUser.innerHTML = `<span class="badge bg-primary me-2">${user.role}</span> ${escapeHtml(user.fullName || user.username)}`;
    }
}

function showAlert(elementId, message, type = 'danger') {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${escapeHtml(message)}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
}

function formatINR(value) {
    if (value === null || value === undefined) return 'Rs. 0.00';
    return 'Rs. ' + Number(value).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatDateTime(val) {
    if (!val) return '-';
    return String(val).replace('T', ' ').substring(0, 16);
}

function statusBadge(status) {
    const map = {
        ACTIVE: 'success',
        APPROVED: 'success',
        SETTLED: 'primary',
        SUCCESS: 'success',
        LOW: 'success',
        PENDING: 'warning text-dark',
        SUBMITTED: 'info text-dark',
        UNDER_REVIEW: 'warning text-dark',
        MEDIUM: 'warning text-dark',
        EXPIRED: 'secondary',
        INACTIVE: 'secondary',
        CANCELLED: 'dark',
        REJECTED: 'danger',
        FAILED: 'danger',
        HIGH: 'danger'
    };
    const cls = map[status] || 'secondary';
    return `<span class="badge bg-${cls}">${escapeHtml(status)}</span>`;
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
