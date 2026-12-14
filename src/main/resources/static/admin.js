/**
 * TraceTest AI - Admin Workspace Controller (admin.js)
 */

document.addEventListener('DOMContentLoaded', () => {
    syncLogoutCsrf();
    loadAdminData();
});

function getCsrfToken() {
    const match = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : '';
}

function syncLogoutCsrf() {
    document.querySelectorAll('.logout-form').forEach(form => {
        const input = form.querySelector('.csrf-input');
        if (input) input.value = getCsrfToken();
        form.addEventListener('submit', () => {
            if (input) input.value = getCsrfToken();
        });
    });
}

async function loadAdminData() {
    try {
        const [statsRes, usersRes] = await Promise.all([
            fetch('/api/admin/stats'),
            fetch('/api/admin/users')
        ]);

        if (statsRes.status === 401 || usersRes.status === 401) {
            window.location.href = '/';
            return;
        }
        if (statsRes.status === 403 || usersRes.status === 403) {
            window.location.href = '/?error=' + encodeURIComponent('Access Denied: You do not have ROLE_ADMIN permissions.');
            return;
        }

        if (statsRes.ok) {
            const stats = await statsRes.json();
            document.getElementById('admin-stat-total').innerText = stats.totalUsers || 0;
            document.getElementById('admin-stat-admins').innerText = stats.adminCount || 0;
            document.getElementById('admin-stat-authors').innerText = stats.authorCount || 0;
            document.getElementById('admin-stat-users').innerText = stats.userCount || 0;
        }

        if (usersRes.ok) {
            const users = await usersRes.json();
            renderUsersTable(users);
        }
    } catch (err) {
        console.error('Failed to load admin data:', err);
        showToast('Error loading admin directory', 'error');
    }
}

function renderUsersTable(users) {
    const tbody = document.getElementById('admin-users-body');
    if (!users || users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">No users found.</td></tr>';
        return;
    }

    tbody.innerHTML = users.map(u => `
        <tr>
            <td><strong>#${u.id}</strong></td>
            <td><strong>${escapeHtml(u.fullName)}</strong></td>
            <td><code>${escapeHtml(u.email)}</code></td>
            <td>${renderRoleBadge(u.role)}</td>
            <td>
                ${u.enabled ? 
                    '<span class="badge badge-passed">Active</span>' : 
                    '<span class="badge badge-failed">Deactivated</span>'
                }
            </td>
            <td class="text-muted"><small>${formatDate(u.createdAt)}</small></td>
            <td class="text-right">
                ${u.role === 'ROLE_ADMIN' ? 
                    '<span class="text-muted" style="font-size:0.75rem;">Protected</span>' : 
                    `<button class="btn btn-secondary btn-sm" onclick="toggleUser(${u.id})">
                        ${u.enabled ? 'Deactivate' : 'Activate'}
                    </button>`
                }
            </td>
        </tr>
    `).join('');
}

async function toggleUser(id) {
    try {
        const res = await fetch(`/api/admin/users/${id}/toggle-status`, {
            method: 'PUT',
            headers: {
                'Accept': 'application/json',
                'X-XSRF-TOKEN': getCsrfToken()
            }
        });

        if (!res.ok) {
            const err = await res.json().catch(() => ({ message: 'Action failed' }));
            throw new Error(err.message || 'Failed to toggle status');
        }

        showToast('User status updated successfully', 'success');
        loadAdminData();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderRoleBadge(role) {
    switch (role) {
        case 'ROLE_ADMIN':
            return '<span class="badge" style="background:#fee2e2; color:#991b1b; border:1px solid #fca5a5;">ROLE_ADMIN</span>';
        case 'ROLE_AUTHOR':
            return '<span class="badge" style="background:#fef3c7; color:#92400e; border:1px solid #fde68a;">ROLE_AUTHOR</span>';
        case 'ROLE_USER':
        default:
            return '<span class="badge" style="background:#e0f2fe; color:#075985; border:1px solid #bae6fd;">ROLE_USER</span>';
    }
}

function formatDate(iso) {
    if (!iso) return '-';
    try {
        const d = new Date(iso);
        return d.toLocaleDateString(undefined, {
            month: 'short', day: 'numeric', year: 'numeric',
            hour: '2-digit', minute: '2-digit'
        });
    } catch {
        return iso;
    }
}

function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerText = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
