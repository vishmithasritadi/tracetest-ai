/**
 * TraceTest AI - Authentication Page Controller (auth.js)
 * Manages tab switching across Admin, Author, and User logins,
 * CSRF synchronization, password visibility toggling, error banners, and public registration.
 */

document.addEventListener('DOMContentLoaded', () => {
    syncCsrfTokens();
    handleUrlParams();
    setupFormSubmitListeners();
});

function getCsrfTokenFromCookie() {
    const match = document.cookie.match(/XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : '';
}

async function syncCsrfTokens() {
    let token = getCsrfTokenFromCookie();
    if (!token) {
        try {
            const res = await fetch('/api/auth/csrf');
            if (res.ok) {
                const data = await res.json();
                token = data.token || getCsrfTokenFromCookie();
            }
        } catch (err) {
            console.warn('Could not fetch CSRF token:', err);
        }
    }
    if (token) {
        document.querySelectorAll('.csrf-input').forEach(input => {
            input.value = token;
        });
    }
    return token;
}

function switchLoginTab(tabName) {
    document.querySelectorAll('.auth-tab-btn').forEach(btn => btn.classList.remove('active'));
    const targetBtn = document.getElementById(`tab-btn-${tabName}`);
    if (targetBtn) targetBtn.classList.add('active');

    document.querySelectorAll('.auth-form-pane').forEach(pane => pane.classList.remove('active'));
    const targetPane = document.getElementById(`form-container-${tabName}`);
    if (targetPane) targetPane.classList.add('active');
}

function togglePasswordVisibility(inputId, buttonEl) {
    const input = document.getElementById(inputId);
    if (!input) return;

    if (input.type === 'password') {
        input.type = 'text';
        buttonEl.innerText = 'Hide';
    } else {
        input.type = 'password';
        buttonEl.innerText = 'Show';
    }
}

function handleUrlParams() {
    const params = new URLSearchParams(window.location.search);
    const alertBox = document.getElementById('auth-alert');

    const tabParam = params.get('tab');
    if (tabParam && ['admin', 'author', 'user'].includes(tabParam.toLowerCase())) {
        switchLoginTab(tabParam.toLowerCase());
    }

    const errorParam = params.get('error');
    if (errorParam) {
        alertBox.className = 'auth-alert alert-error';
        alertBox.innerHTML = `<span>⚠️ ${escapeHtml(errorParam)}</span><button class="alert-close" type="button" onclick="closeAlert()">&times;</button>`;
        alertBox.style.display = 'flex';
    }

    if (params.get('logout') === 'true') {
        alertBox.className = 'auth-alert alert-success';
        alertBox.innerHTML = `<span>✓ You have been logged out securely. Session invalidated.</span><button class="alert-close" type="button" onclick="closeAlert()">&times;</button>`;
        alertBox.style.display = 'flex';
    }
}

function closeAlert() {
    const alertBox = document.getElementById('auth-alert');
    if (alertBox) alertBox.style.display = 'none';
}

function setupFormSubmitListeners() {
    ['user', 'author', 'admin'].forEach(type => {
        const form = document.getElementById(`${type}-login-form`);
        const btn = document.getElementById(`btn-login-${type}`);
        if (form && btn) {
            form.addEventListener('submit', () => {
                const token = getCsrfTokenFromCookie();
                const csrfInput = form.querySelector('.csrf-input');
                if (csrfInput && token) {
                    csrfInput.value = token;
                }
                btn.disabled = true;
                btn.innerHTML = `<span class="spinner"></span> <span>Authenticating...</span>`;
            });
        }
    });
}

// ===================================================================
// Registration Modal & API Handling
// ===================================================================
function openRegisterModal() {
    const modal = document.getElementById('register-modal');
    const err = document.getElementById('register-error');
    if (err) err.style.display = 'none';
    if (modal) modal.classList.add('active');
}

function closeModal(id) {
    const modal = document.getElementById(id);
    if (modal) modal.classList.remove('active');
}

window.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal')) {
        e.target.classList.remove('active');
    }
});

async function handlePublicRegister(event) {
    event.preventDefault();
    const btn = document.getElementById('btn-register-submit');
    const errBox = document.getElementById('register-error');
    errBox.style.display = 'none';

    const payload = {
        fullName: document.getElementById('reg-fullname').value.trim(),
        email: document.getElementById('reg-email').value.trim(),
        password: document.getElementById('reg-password').value
    };

    btn.disabled = true;
    btn.innerText = 'Creating account...';

    try {
        const csrfToken = await syncCsrfTokens();
        const headers = { 'Content-Type': 'application/json' };
        if (csrfToken) {
            headers['X-XSRF-TOKEN'] = csrfToken;
        }

        const res = await fetch('/api/auth/register', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const data = await res.json().catch(() => ({ message: 'Registration failed.' }));
            if (data.validationErrors) {
                const details = Object.values(data.validationErrors).join(' ');
                throw new Error(details || data.message);
            }
            throw new Error(data.message || 'Registration failed.');
        }

        closeModal('register-modal');
        document.getElementById('register-form').reset();
        switchLoginTab('user');
        document.getElementById('user-email').value = payload.email;

        const alertBox = document.getElementById('auth-alert');
        alertBox.className = 'auth-alert alert-success';
        alertBox.innerHTML = `<span>✓ Registration successful! Your account has been assigned <strong>ROLE_USER</strong>. Please sign in below.</span><button class="alert-close" type="button" onclick="closeAlert()">&times;</button>`;
        alertBox.style.display = 'flex';
    } catch (err) {
        errBox.innerText = err.message;
        errBox.style.display = 'block';
    } finally {
        btn.disabled = false;
        btn.innerText = 'Create User Account';
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}
