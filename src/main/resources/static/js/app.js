/**
 * Shared frontend client, JWT session management, sidebar builder, and UI helpers
 * for Direct Agent DSA - Bank Loan Service Management System.
 */
const DSA = (() => {
    const TOKEN_KEY = "dsa_jwt_token";
    const USER_KEY = "dsa_user_info";

    function saveSession(authData) {
        localStorage.setItem(TOKEN_KEY, authData.token);
        localStorage.setItem(USER_KEY, JSON.stringify({
            userId: authData.userId,
            username: authData.username,
            fullName: authData.fullName,
            email: authData.email,
            role: authData.role,
            code: authData.code
        }));
    }

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function getUser() {
        const raw = localStorage.getItem(USER_KEY);
        if (!raw) return null;
        try {
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function logout() {
        const token = getToken();
        if (token) {
            fetch("/api/auth/logout", {
                method: "POST",
                headers: { "Authorization": "Bearer " + token }
            }).catch(() => {});
        }
        clearSession();
        window.location.href = "/login.html";
    }

    function requireAuth(allowedRoles = null) {
        const token = getToken();
        const user = getUser();
        if (!token || !user) {
            window.location.href = "/login.html";
            return null;
        }
        if (allowedRoles && !allowedRoles.includes(user.role)) {
            redirectByRole(user.role);
            return null;
        }
        return user;
    }

    function redirectByRole(role) {
        if (role === "ADMIN") {
            window.location.href = "/admin-dashboard.html";
        } else if (role === "AGENT") {
            window.location.href = "/agent-dashboard.html";
        } else {
            window.location.href = "/customer-dashboard.html";
        }
    }

    async function api(url, options = {}) {
        const token = getToken();
        const headers = options.headers ? { ...options.headers } : {};
        if (token) {
            headers["Authorization"] = "Bearer " + token;
        }
        if (!(options.body instanceof FormData) && !headers["Content-Type"]) {
            headers["Content-Type"] = "application/json";
        }

        const response = await fetch(url, { ...options, headers });
        if (response.status === 401) {
            clearSession();
            if (!window.location.pathname.endsWith("/login.html") && window.location.pathname !== "/") {
                window.location.href = "/login.html";
            }
            const errData = await safeJson(response);
            throw new Error(errData?.message || "Authentication required");
        }

        const data = await safeJson(response);
        if (!response.ok) {
            let msg = data?.message || ("Request failed (" + response.status + ")");
            if (data?.validationErrors) {
                const details = Object.entries(data.validationErrors)
                    .map(([k, v]) => `${k}: ${v}`)
                    .join("; ");
                msg += " — " + details;
            }
            throw new Error(msg);
        }
        return data;
    }

    async function safeJson(res) {
        const text = await res.text();
        if (!text) return null;
        try {
            return JSON.parse(text);
        } catch {
            return { message: text };
        }
    }

    function formatCurrency(val) {
        const num = Number(val || 0);
        return "₹" + num.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
    }

    function formatDate(val) {
        if (!val) return "—";
        const d = new Date(val);
        if (isNaN(d.getTime())) return String(val);
        return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
    }

    function statusBadge(status) {
        const map = {
            SUBMITTED: "bg-primary-subtle text-primary border border-primary-subtle",
            UNDER_REVIEW: "bg-info-subtle text-info-emphasis border border-info-subtle",
            DOCUMENT_PENDING: "bg-warning-subtle text-warning-emphasis border border-warning-subtle",
            APPROVED: "bg-success-subtle text-success border border-success-subtle",
            DISBURSED: "bg-success text-white",
            REJECTED: "bg-danger-subtle text-danger border border-danger-subtle",
            CANCELLED: "bg-secondary-subtle text-secondary border border-secondary-subtle",
            PENDING: "bg-warning-subtle text-warning-emphasis",
            PAID: "bg-success-subtle text-success",
            ACTIVE: "bg-success-subtle text-success",
            INACTIVE: "bg-secondary-subtle text-secondary",
            SUSPENDED: "bg-danger-subtle text-danger",
            UPLOADED: "bg-info-subtle text-info-emphasis",
            VERIFIED: "bg-success-subtle text-success"
        };
        const cls = map[status] || "bg-light text-dark";
        return `<span class="badge badge-status ${cls}">${String(status || "").replaceAll("_", " ")}</span>`;
    }

    function showToast(message, type = "success") {
        let container = document.getElementById("dsaToastContainer");
        if (!container) {
            container = document.createElement("div");
            container.id = "dsaToastContainer";
            container.className = "toast-container position-fixed bottom-0 end-0 p-3";
            container.style.zIndex = "1100";
            document.body.appendChild(container);
        }
        const bg = type === "danger" ? "text-bg-danger" : type === "warning" ? "text-bg-warning" : "text-bg-success";
        const toastEl = document.createElement("div");
        toastEl.className = `toast align-items-center ${bg} border-0`;
        toastEl.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${escapeHtml(message)}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>`;
        container.appendChild(toastEl);
        const toast = new bootstrap.Toast(toastEl, { delay: 3500 });
        toast.show();
        toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
    }

    function escapeHtml(str) {
        return String(str ?? "")
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    function renderShell(activePage, pageTitle) {
        const user = getUser();
        if (!user) return;

        const linksByRole = {
            ADMIN: [
                { section: "Overview" },
                { id: "admin-dashboard", label: "Admin Dashboard", icon: "bi-speedometer2", href: "/admin-dashboard.html" },
                { id: "reports", label: "Reports & Analytics", icon: "bi-bar-chart-line", href: "/reports.html" },
                { section: "Operations" },
                { id: "applications", label: "Loan Applications", icon: "bi-file-earmark-text", href: "/applications.html" },
                { id: "add-application", label: "New Application", icon: "bi-plus-circle", href: "/add-application.html" },
                { id: "documents", label: "Documents", icon: "bi-folder2-open", href: "/documents.html" },
                { section: "Management" },
                { id: "agents", label: "DSA Agents", icon: "bi-person-badge", href: "/agents.html" },
                { id: "customers", label: "Customers", icon: "bi-people", href: "/customers.html" },
                { id: "loan-products", label: "Loan Products", icon: "bi-bank2", href: "/loan-products.html" },
                { id: "commissions", label: "Commissions", icon: "bi-cash-coin", href: "/commissions.html" }
            ],
            AGENT: [
                { section: "Agent Workspace" },
                { id: "agent-dashboard", label: "Agent Dashboard", icon: "bi-speedometer2", href: "/agent-dashboard.html" },
                { id: "customers", label: "Customers", icon: "bi-people", href: "/customers.html" },
                { id: "add-application", label: "Apply for Loan", icon: "bi-plus-circle", href: "/add-application.html" },
                { id: "applications", label: "My Applications", icon: "bi-file-earmark-text", href: "/applications.html" },
                { id: "documents", label: "Documents", icon: "bi-folder2-open", href: "/documents.html" },
                { section: "Catalog & Earnings" },
                { id: "loan-products", label: "Loan Products", icon: "bi-bank2", href: "/loan-products.html" },
                { id: "commissions", label: "My Commissions", icon: "bi-cash-coin", href: "/commissions.html" },
                { id: "agent-profile", label: "My Profile", icon: "bi-person-circle", href: "/agent-profile.html" }
            ],
            CUSTOMER: [
                { section: "Customer Portal" },
                { id: "customer-dashboard", label: "My Dashboard", icon: "bi-speedometer2", href: "/customer-dashboard.html" },
                { id: "loan-products", label: "Loan Products", icon: "bi-bank2", href: "/loan-products.html" },
                { id: "add-application", label: "Apply for Loan", icon: "bi-plus-circle", href: "/add-application.html" },
                { id: "applications", label: "My Applications", icon: "bi-file-earmark-text", href: "/applications.html" },
                { id: "documents", label: "My Documents", icon: "bi-folder2-open", href: "/documents.html" }
            ]
        };

        const navItems = (linksByRole[user.role] || []).map(item => {
            if (item.section) {
                return `<div class="sidebar-section-label">${item.section}</div>`;
            }
            const activeCls = item.id === activePage ? "active" : "";
            return `<a class="nav-link ${activeCls}" href="${item.href}"><i class="bi ${item.icon}"></i><span>${item.label}</span></a>`;
        }).join("");

        const sidebarEl = document.getElementById("sidebarNav");
        if (sidebarEl) {
            sidebarEl.innerHTML = `
                <div class="sidebar-brand d-flex align-items-center justify-content-between">
                    <div class="d-flex align-items-center gap-2">
                        <span class="brand-icon"><i class="bi bi-building-check"></i></span>
                        <div>
                            <div class="fw-bold text-white lh-1">Direct Agent DSA</div>
                            <small class="text-info" style="font-size:0.72rem;">Loan Service System</small>
                        </div>
                    </div>
                    <button class="btn btn-sm btn-outline-light d-lg-none" onclick="document.getElementById('sidebarNav').classList.remove('show')">
                        <i class="bi bi-x-lg"></i>
                    </button>
                </div>
                <div class="py-2 flex-grow-1">${navItems}</div>
                <div class="p-3 border-top border-secondary-subtle">
                    <div class="small text-white fw-semibold text-truncate">${escapeHtml(user.fullName)}</div>
                    <div class="small text-info mb-2">${escapeHtml(user.role)} • ${escapeHtml(user.code || "")}</div>
                    <button class="btn btn-sm btn-outline-light w-100" onclick="DSA.logout()">
                        <i class="bi bi-box-arrow-right me-1"></i> Logout
                    </button>
                </div>`;
        }

        const topbarEl = document.getElementById("topbarNav");
        if (topbarEl) {
            topbarEl.innerHTML = `
                <div class="d-flex align-items-center gap-3">
                    <button class="btn btn-outline-secondary btn-sm d-lg-none" onclick="document.getElementById('sidebarNav').classList.toggle('show')">
                        <i class="bi bi-list fs-5"></i>
                    </button>
                    <div>
                        <h5 class="mb-0 fw-bold text-navy">${escapeHtml(pageTitle)}</h5>
                        <small class="text-muted">Direct Agent DSA Banking &amp; Loan Operations</small>
                    </div>
                </div>
                <div class="d-flex align-items-center gap-3">
                    <span class="badge bg-primary-subtle text-primary border border-primary-subtle px-3 py-2">
                        <i class="bi bi-shield-check me-1"></i> ${escapeHtml(user.role)}
                    </span>
                    <span class="d-none d-md-inline small fw-semibold text-secondary">${escapeHtml(user.email)}</span>
                </div>`;
        }
    }

    return {
        saveSession,
        getToken,
        getUser,
        clearSession,
        logout,
        requireAuth,
        redirectByRole,
        api,
        formatCurrency,
        formatDate,
        statusBadge,
        showToast,
        escapeHtml,
        renderShell
    };
})();
