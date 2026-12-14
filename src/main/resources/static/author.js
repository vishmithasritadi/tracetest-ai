/**
 * TraceTest AI - Author Workspace Controller (author.js)
 */

document.addEventListener('DOMContentLoaded', () => {
    syncLogoutCsrf();
    loadAuthorOverview();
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

async function loadAuthorOverview() {
    try {
        const res = await fetch('/api/author/overview');

        if (res.status === 401) {
            window.location.href = '/';
            return;
        }
        if (res.status === 403) {
            window.location.href = '/?error=' + encodeURIComponent('Access Denied: You do not have ROLE_AUTHOR permissions.');
            return;
        }

        if (res.ok) {
            const data = await res.json();
            renderProjectProfile(data.project);
            renderStats(data.stats);
            renderArchitecture(data.architectureHighlights);
            renderDocumentationLinks(data.documentationLinks);
            checkAdminPrivilege();
        }
    } catch (err) {
        console.error('Failed to load author overview:', err);
    }
}

function renderProjectProfile(project) {
    if (!project) return;
    document.getElementById('author-display-name').innerText = project.author || 'Author';
    document.getElementById('author-display-email').innerText = project.authorEmail || '';
    document.getElementById('author-role-badge').innerText = project.role || 'ROLE_AUTHOR';
    document.getElementById('author-project-title').innerText = project.title || 'TraceTest AI';
    document.getElementById('author-stack-summary').innerText = project.stackSummary || '';
}

function renderStats(stats) {
    if (!stats) return;
    document.getElementById('author-stat-total').innerText = stats.totalTestCases || 0;
    document.getElementById('author-stat-pass-rate').innerText = `${(stats.passRatePercentage || 0).toFixed(1)}%`;
    document.getElementById('author-stat-passed-sub').innerText = `${stats.passedTestCases || 0} passed tests`;
    document.getElementById('author-stat-failed').innerText = stats.failedTestCases || 0;
    document.getElementById('author-stat-bugs').innerText = stats.totalBugs || 0;
    document.getElementById('author-stat-critical-sub').innerText = `${stats.criticalBugs || 0} Critical defects`;
}

function renderArchitecture(highlights) {
    const container = document.getElementById('author-architecture-container');
    if (!highlights || highlights.length === 0) {
        container.innerHTML = '<p class="text-muted">No highlights available.</p>';
        return;
    }

    container.innerHTML = highlights.map(h => `
        <div class="hero-feature-item" style="margin-bottom: 0.85rem;">
            <span class="hero-feature-icon" style="background:#eef2ff; color:#4f46e5;">✨</span>
            <div>
                <strong>${escapeHtml(h.topic)}</strong>
                <p style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 2px;">${escapeHtml(h.detail)}</p>
            </div>
        </div>
    `).join('');
}

function renderDocumentationLinks(links) {
    const container = document.getElementById('author-docs-container');
    if (!container) return;
    if (!links || links.length === 0) {
        container.innerHTML = '<p class="text-muted">No documentation links configured.</p>';
        return;
    }

    container.innerHTML = links.map(link => `
        <a href="${escapeHtml(link.target)}" class="btn btn-secondary" ${link.target.startsWith('/api/') ? 'target="_blank"' : ''}>
            ${escapeHtml(link.label)}
        </a>
    `).join('');
}

async function checkAdminPrivilege() {
    try {
        const res = await fetch('/api/auth/me');
        if (res.ok) {
            const user = await res.json();
            if (user.role === 'ROLE_ADMIN') {
                const adminLink = document.getElementById('author-admin-link');
                if (adminLink) {
                    adminLink.innerHTML = '<a href="/admin" class="btn btn-secondary btn-sm" style="background:#fee2e2; color:#991b1b; text-decoration:none;">👑 Admin Console</a>';
                }
            }
        }
    } catch (e) {
        // ignore
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
