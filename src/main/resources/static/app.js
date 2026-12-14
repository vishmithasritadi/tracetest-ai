/**
 * TraceTest AI - Frontend Application Controller
 * Handles REST API communication, dynamic DOM rendering, and user workflows.
 */

const API_BASE = '/api';

// Cached state
let allTestCasesCache = [];
let allModulesCache = [];
let currentUserProfile = null;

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

async function apiFetch(url, options = {}) {
    const opts = { ...options };
    opts.headers = {
        'Accept': 'application/json',
        ...(opts.headers || {})
    };
    if (opts.method && opts.method !== 'GET') {
        const csrf = getCsrfToken();
        if (csrf) {
            opts.headers['X-XSRF-TOKEN'] = csrf;
        }
    }
    const response = await fetch(url, opts);
    if (response.status === 401) {
        window.location.href = '/';
    }
    return response;
}

// ===================================================================
// Initialization & Navigation
// ===================================================================
document.addEventListener('DOMContentLoaded', () => {
    syncLogoutCsrf();
    setupNavigation();
    loadCurrentUserProfile();
    loadDashboard();
    loadModules();
    loadTestCases();
    loadBugs();
    loadReport();
});

async function loadCurrentUserProfile() {
    try {
        const res = await fetch(`${API_BASE}/auth/me`);
        if (res.status === 401) {
            window.location.href = '/';
            return;
        }
        if (res.ok) {
            const profile = await res.json();
            currentUserProfile = profile;
            const nameEl = document.getElementById('current-user-name');
            const roleEl = document.getElementById('current-user-role');
            if (nameEl) nameEl.innerText = profile.fullName || profile.email;
            if (roleEl) roleEl.innerText = profile.roleDisplay || profile.role;

            const extraLinks = document.getElementById('extra-nav-links');
            if (extraLinks) {
                let linksHtml = '';
                if (profile.role === 'ROLE_ADMIN') {
                    linksHtml += '<a href="/admin" class="btn btn-secondary btn-sm" style="background:#fee2e2; color:#991b1b; text-decoration:none;">👑 Admin</a>';
                }
                if (profile.role === 'ROLE_AUTHOR' || profile.role === 'ROLE_ADMIN') {
                    linksHtml += '<a href="/author" class="btn btn-secondary btn-sm" style="background:#fef3c7; color:#92400e; text-decoration:none;">✍️ Author</a>';
                }
                extraLinks.innerHTML = linksHtml;
            }
        }
    } catch (e) {
        console.warn('Could not load user profile', e);
    }
}

function setupNavigation() {
    const tabs = document.querySelectorAll('.nav-tab');
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            tabs.forEach(t => t.classList.remove('active'));
            document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

            tab.classList.add('active');
            const targetId = tab.getAttribute('data-tab');
            const targetPane = document.getElementById(targetId);
            if (targetPane) {
                targetPane.classList.add('active');
            }

            // Refresh tab-specific data on switch
            if (targetId === 'dashboard-tab') loadDashboard();
            if (targetId === 'testcases-tab') loadTestCases();
            if (targetId === 'bugs-tab') loadBugs();
            if (targetId === 'reports-tab') loadReport();
        });
    });
}

// ===================================================================
// 1. Dashboard Functions
// ===================================================================
async function loadDashboard() {
    try {
        const [statsRes, recentRes] = await Promise.all([
            fetch(`${API_BASE}/dashboard/stats`),
            fetch(`${API_BASE}/executions/recent`)
        ]);

        if (statsRes.ok) {
            const stats = await statsRes.json();
            renderDashboardStats(stats);
        }

        if (recentRes.ok) {
            const recent = await recentRes.json();
            renderRecentExecutions(recent);
        }
    } catch (err) {
        console.error('Failed to load dashboard:', err);
        showToast('Error loading dashboard statistics', 'error');
    }
}

function renderDashboardStats(stats) {
    document.getElementById('stat-total').innerText = stats.totalTestCases || 0;
    document.getElementById('stat-passed').innerText = stats.passedTestCases || 0;
    document.getElementById('stat-failed').innerText = stats.failedTestCases || 0;
    document.getElementById('stat-pending').innerText = stats.pendingTestCases || 0;
    document.getElementById('stat-executions-count').innerText = `${stats.totalExecutions || 0} recorded executions`;

    const rate = stats.passRatePercentage || 0;
    document.getElementById('stat-pass-rate').innerText = `${rate.toFixed(1)}%`;
    document.getElementById('pass-rate-bar').style.width = `${Math.min(100, Math.max(0, rate))}%`;

    document.getElementById('stat-bugs').innerText = stats.totalBugs || 0;
    document.getElementById('stat-critical-bugs').innerText = stats.criticalBugs || 0;

    // Render Module distribution
    const moduleContainer = document.getElementById('module-stats-container');
    if (stats.moduleStats && Object.keys(stats.moduleStats).length > 0) {
        let html = '<div class="module-chip-list">';
        for (const [moduleName, count] of Object.entries(stats.moduleStats)) {
            html += `
                <div class="module-chip-item">
                    <span>${escapeHtml(moduleName)}</span>
                    <span class="module-count-badge">${count} tests</span>
                </div>
            `;
        }
        html += '</div>';
        moduleContainer.innerHTML = html;
    } else {
        moduleContainer.innerHTML = '<p class="text-muted">No modules registered yet.</p>';
    }
}

function renderRecentExecutions(executions) {
    const tbody = document.getElementById('recent-executions-body');
    if (!executions || executions.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted">No test executions recorded yet.</td></tr>';
        return;
    }

    tbody.innerHTML = executions.map(ex => `
        <tr>
            <td>
                <strong>#${ex.testCaseId}</strong> ${escapeHtml(ex.testCaseTitle || 'Test Case')}
            </td>
            <td>${renderExecutionBadge(ex.executionStatus)}</td>
            <td>${escapeHtml(ex.executedBy)}</td>
            <td class="text-muted">${formatDate(ex.executedAt)}</td>
        </tr>
    `).join('');
}

// ===================================================================
// 2. Test Cases Management
// ===================================================================
async function loadModules() {
    try {
        const res = await fetch(`${API_BASE}/test-cases/modules`);
        if (res.ok) {
            allModulesCache = await res.json();
            const select = document.getElementById('filter-module');
            select.innerHTML = '<option value="">All Modules</option>' +
                allModulesCache.map(m => `<option value="${escapeHtml(m)}">${escapeHtml(m)}</option>`).join('');
        }
    } catch (err) {
        console.error('Failed to load modules:', err);
    }
}

async function loadTestCases() {
    const status = document.getElementById('filter-status').value;
    const module = document.getElementById('filter-module').value;

    let url = `${API_BASE}/test-cases?`;
    if (status) url += `status=${encodeURIComponent(status)}&`;
    if (module) url += `module=${encodeURIComponent(module)}&`;

    try {
        const res = await fetch(url);
        if (res.ok) {
            allTestCasesCache = await res.json();
            renderTestCasesTable(allTestCasesCache);
            populateBugModalTestCaseDropdown(allTestCasesCache);
        }
    } catch (err) {
        console.error('Failed to load test cases:', err);
        showToast('Error loading test cases', 'error');
    }
}

function renderTestCasesTable(testCases) {
    const tbody = document.getElementById('testcases-body');
    if (!testCases || testCases.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">No test cases match the current filter.</td></tr>';
        return;
    }

    tbody.innerHTML = testCases.map(tc => `
        <tr>
            <td><strong>TC-${tc.id}</strong></td>
            <td>
                <div style="font-weight: 600; color: var(--text-primary); margin-bottom: 2px;">
                    ${escapeHtml(tc.title)}
                </div>
                <div class="text-muted" style="font-size: 0.8rem; max-width: 420px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">
                    ${escapeHtml(tc.description || 'No description provided.')}
                </div>
            </td>
            <td><span class="badge" style="background:#f1f5f9; color:#334155;">${escapeHtml(tc.moduleName)}</span></td>
            <td><span style="font-size: 0.8rem; font-weight: 500;">${tc.testType}</span></td>
            <td>${renderPriorityText(tc.priority)}</td>
            <td>${renderStatusBadge(tc.status)}</td>
            <td class="text-right">
                <div class="btn-action-group">
                    <button class="btn btn-secondary btn-sm" title="Run Test" onclick="openExecuteModal(${tc.id}, '${escapeQuote(tc.title)}')">▶ Run</button>
                    <button class="btn btn-secondary btn-sm" title="Execution History" onclick="openHistoryModal(${tc.id}, '${escapeQuote(tc.title)}')">📜 ${tc.executionCount || 0}</button>
                    <button class="btn btn-secondary btn-sm" title="Report Linked Bug" onclick="openQuickBugModal(${tc.id})">🐛</button>
                    <button class="btn btn-secondary btn-sm" title="Edit Test Case" onclick="openEditTestCaseModal(${tc.id})">✏</button>
                    <button class="btn btn-secondary btn-sm" title="Delete Test Case" onclick="handleDeleteTestCase(${tc.id})">🗑</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function filterTestCasesTable() {
    const query = document.getElementById('search-input').value.toLowerCase().trim();
    if (!query) {
        renderTestCasesTable(allTestCasesCache);
        return;
    }
    const filtered = allTestCasesCache.filter(tc =>
        tc.title.toLowerCase().includes(query) ||
        (tc.description && tc.description.toLowerCase().includes(query)) ||
        (tc.moduleName && tc.moduleName.toLowerCase().includes(query))
    );
    renderTestCasesTable(filtered);
}

function resetFilters() {
    document.getElementById('filter-status').value = '';
    document.getElementById('filter-module').value = '';
    document.getElementById('search-input').value = '';
    loadTestCases();
}

// Create & Edit Test Case Modals
function openCreateTestCaseModal() {
    document.getElementById('testcase-modal-title').innerText = 'Create New Test Case';
    document.getElementById('tc-form-id').value = '';
    document.getElementById('testcase-form').reset();
    openModal('testcase-modal');
}

async function openEditTestCaseModal(id) {
    try {
        const res = await fetch(`${API_BASE}/test-cases/${id}`);
        if (!res.ok) throw new Error('Failed to fetch test case details');
        const tc = await res.json();

        document.getElementById('testcase-modal-title').innerText = `Edit Test Case #TC-${tc.id}`;
        document.getElementById('tc-form-id').value = tc.id;
        document.getElementById('tc-form-title').value = tc.title;
        document.getElementById('tc-form-module').value = tc.moduleName;
        document.getElementById('tc-form-type').value = tc.testType;
        document.getElementById('tc-form-priority').value = tc.priority;
        document.getElementById('tc-form-description').value = tc.description || '';
        document.getElementById('tc-form-steps').value = tc.testSteps || '';
        document.getElementById('tc-form-expected').value = tc.expectedResult || '';

        openModal('testcase-modal');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function handleSaveTestCase(event) {
    event.preventDefault();
    const id = document.getElementById('tc-form-id').value;

    const payload = {
        title: document.getElementById('tc-form-title').value.trim(),
        moduleName: document.getElementById('tc-form-module').value.trim(),
        testType: document.getElementById('tc-form-type').value,
        priority: document.getElementById('tc-form-priority').value,
        description: document.getElementById('tc-form-description').value.trim(),
        testSteps: document.getElementById('tc-form-steps').value.trim(),
        expectedResult: document.getElementById('tc-form-expected').value.trim()
    };

    try {
        const url = id ? `${API_BASE}/test-cases/${id}` : `${API_BASE}/test-cases`;
        const method = id ? 'PUT' : 'POST';

        const res = await apiFetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || 'Validation failed');
        }

        closeModal('testcase-modal');
        showToast(id ? 'Test Case updated successfully!' : 'Test Case created successfully!', 'success');
        loadTestCases();
        loadModules();
        loadDashboard();
    } catch (err) {
        showToast(`Save error: ${err.message}`, 'error');
    }
}

async function handleDeleteTestCase(id) {
    if (!confirm(`Are you sure you want to delete Test Case #TC-${id}? All associated execution history will also be removed.`)) {
        return;
    }

    try {
        const res = await apiFetch(`${API_BASE}/test-cases/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Failed to delete test case');
        showToast('Test Case deleted successfully', 'success');
        loadTestCases();
        loadModules();
        loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ===================================================================
// 3. Test Execution Recording
// ===================================================================
function openExecuteModal(id, title) {
    document.getElementById('exec-tc-id').value = id;
    document.getElementById('exec-tc-title').innerText = `TC-${id}: ${title}`;
    document.getElementById('exec-form').reset();
    document.getElementById('exec-by').value = (currentUserProfile && (currentUserProfile.fullName || currentUserProfile.email)) || '';
    openModal('execute-modal');
}

async function handleRecordExecution(event) {
    event.preventDefault();
    const tcId = document.getElementById('exec-tc-id').value;

    const payload = {
        executedBy: document.getElementById('exec-by').value.trim(),
        status: document.getElementById('exec-status').value,
        actualResult: document.getElementById('exec-actual').value.trim(),
        executionNotes: document.getElementById('exec-notes').value.trim()
    };

    try {
        const res = await apiFetch(`${API_BASE}/test-cases/${tcId}/execute`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || 'Execution recording failed');
        }

        closeModal('execute-modal');
        showToast(`Execution recorded: Status updated to ${payload.status}!`, 'success');
        loadTestCases();
        loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function openHistoryModal(id, title) {
    document.getElementById('history-tc-title').innerText = `TC-${id}: ${title}`;
    openModal('history-modal');

    const tbody = document.getElementById('history-body');
    tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted">Loading run history...</td></tr>';

    try {
        const res = await fetch(`${API_BASE}/test-cases/${id}/executions`);
        if (!res.ok) throw new Error('Could not load history');
        const history = await res.json();

        if (history.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted">No runs recorded for this test case yet.</td></tr>';
            return;
        }

        tbody.innerHTML = history.map(h => `
            <tr>
                <td>${renderExecutionBadge(h.executionStatus)}</td>
                <td><strong>${escapeHtml(h.executedBy)}</strong></td>
                <td class="text-muted">${formatDate(h.executedAt)}</td>
                <td><small>${escapeHtml(h.executionNotes || 'No notes')}</small></td>
            </tr>
        `).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-center text-muted">Error loading history: ${err.message}</td></tr>`;
    }
}

// ===================================================================
// 4. Bug Tracking
// ===================================================================
async function loadBugs() {
    const status = document.getElementById('filter-bug-status').value;
    const severity = document.getElementById('filter-bug-severity').value;

    let url = `${API_BASE}/bugs?`;
    if (status) url += `status=${encodeURIComponent(status)}&`;
    if (severity) url += `severity=${encodeURIComponent(severity)}&`;

    try {
        const res = await fetch(url);
        if (res.ok) {
            const bugs = await res.json();
            renderBugsTable(bugs);
        }
    } catch (err) {
        console.error('Failed to load bugs:', err);
        showToast('Error loading bug reports', 'error');
    }
}

function renderBugsTable(bugs) {
    const tbody = document.getElementById('bugs-body');
    if (!bugs || bugs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted">No defects matching selected filters.</td></tr>';
        return;
    }

    tbody.innerHTML = bugs.map(b => `
        <tr>
            <td><strong>BUG-${b.id}</strong></td>
            <td>
                <div style="font-weight: 600; color: var(--text-primary); margin-bottom: 2px;">
                    ${escapeHtml(b.title)}
                </div>
                <div class="text-muted" style="font-size: 0.8rem; max-width: 380px;">
                    ${escapeHtml(b.description)}
                </div>
            </td>
            <td>
                ${b.testCaseId ? `<a href="javascript:void(0)" onclick="openEditTestCaseModal(${b.testCaseId})" style="color: var(--primary); font-weight: 600; text-decoration: none;">TC-${b.testCaseId}: ${escapeHtml(b.testCaseTitle || '')}</a>` : '<span class="text-muted">Standalone</span>'}
            </td>
            <td>${renderSeverityBadge(b.severity)}</td>
            <td>${renderBugStatusBadge(b.status)}</td>
            <td><small>${escapeHtml(b.reportedBy)}<br><span class="text-muted">${formatDate(b.reportedAt)}</span></small></td>
            <td class="text-right">
                <div class="btn-action-group">
                    ${b.status !== 'RESOLVED' && b.status !== 'CLOSED' ? 
                        `<button class="btn btn-secondary btn-sm" title="Mark as Resolved" onclick="quickUpdateBugStatus(${b.id}, 'RESOLVED')">✓ Resolve</button>` : 
                        `<button class="btn btn-secondary btn-sm" title="Reopen Bug" onclick="quickUpdateBugStatus(${b.id}, 'OPEN')">↻ Reopen</button>`
                    }
                    <button class="btn btn-secondary btn-sm" title="Edit Bug" onclick="openEditBugModal(${b.id})">✏</button>
                    <button class="btn btn-secondary btn-sm" title="Delete Bug" onclick="handleDeleteBug(${b.id})">🗑</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function resetBugFilters() {
    document.getElementById('filter-bug-status').value = '';
    document.getElementById('filter-bug-severity').value = '';
    loadBugs();
}

function populateBugModalTestCaseDropdown(testCases) {
    const select = document.getElementById('bug-form-tc');
    if (!select) return;
    const currentVal = select.value;
    select.innerHTML = '<option value="">-- No Linked Test Case --</option>' +
        testCases.map(tc => `<option value="${tc.id}">TC-${tc.id}: ${escapeHtml(tc.title)}</option>`).join('');
    if (currentVal) select.value = currentVal;
}

function openCreateBugModal(preselectedTestCaseId = null) {
    document.getElementById('bug-modal-title').innerText = 'Report Defect / Bug';
    document.getElementById('bug-form-id').value = '';
    document.getElementById('bug-form').reset();
    document.getElementById('bug-form-reporter').value = (currentUserProfile && (currentUserProfile.fullName || currentUserProfile.email)) || '';
    if (preselectedTestCaseId) {
        document.getElementById('bug-form-tc').value = preselectedTestCaseId;
    }
    openModal('bug-modal');
}

function openQuickBugModal(testCaseId) {
    openCreateBugModal(testCaseId);
}

async function openEditBugModal(id) {
    try {
        const res = await fetch(`${API_BASE}/bugs/${id}`);
        if (!res.ok) throw new Error('Failed to fetch bug details');
        const bug = await res.json();

        document.getElementById('bug-modal-title').innerText = `Edit Defect #BUG-${bug.id}`;
        document.getElementById('bug-form-id').value = bug.id;
        document.getElementById('bug-form-title').value = bug.title;
        document.getElementById('bug-form-desc').value = bug.description;
        document.getElementById('bug-form-severity').value = bug.severity;
        document.getElementById('bug-form-status').value = bug.status;
        document.getElementById('bug-form-reporter').value = bug.reportedBy;
        document.getElementById('bug-form-tc').value = bug.testCaseId || '';

        openModal('bug-modal');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function handleSaveBug(event) {
    event.preventDefault();
    const id = document.getElementById('bug-form-id').value;
    const tcIdVal = document.getElementById('bug-form-tc').value;

    const payload = {
        testCaseId: tcIdVal ? parseInt(tcIdVal) : null,
        title: document.getElementById('bug-form-title').value.trim(),
        description: document.getElementById('bug-form-desc').value.trim(),
        severity: document.getElementById('bug-form-severity').value,
        status: document.getElementById('bug-form-status').value,
        reportedBy: document.getElementById('bug-form-reporter').value.trim()
    };

    try {
        const url = id ? `${API_BASE}/bugs/${id}` : `${API_BASE}/bugs`;
        const method = id ? 'PUT' : 'POST';

        const res = await apiFetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errData = await res.json();
            throw new Error(errData.message || 'Bug save failed');
        }

        closeModal('bug-modal');
        showToast(id ? 'Bug updated successfully!' : 'Bug reported successfully!', 'success');
        loadBugs();
        loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function quickUpdateBugStatus(id, newStatus) {
    try {
        const getRes = await fetch(`${API_BASE}/bugs/${id}`);
        if (!getRes.ok) throw new Error('Failed to retrieve bug');
        const bug = await getRes.json();

        const payload = {
            testCaseId: bug.testCaseId,
            title: bug.title,
            description: bug.description,
            severity: bug.severity,
            status: newStatus,
            reportedBy: bug.reportedBy
        };

        const updateRes = await apiFetch(`${API_BASE}/bugs/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!updateRes.ok) throw new Error('Status update failed');
        showToast(`Bug marked as ${newStatus}`, 'success');
        loadBugs();
        loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function handleDeleteBug(id) {
    if (!confirm(`Are you sure you want to delete Bug #BUG-${id}?`)) {
        return;
    }

    try {
        const res = await apiFetch(`${API_BASE}/bugs/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Failed to delete bug');
        showToast('Bug ticket removed', 'success');
        loadBugs();
        loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ===================================================================
// 5. QA Summary Report
// ===================================================================
async function loadReport() {
    try {
        const res = await fetch(`${API_BASE}/reports/summary`);
        if (!res.ok) throw new Error('Could not load summary report');
        const report = await res.json();

        document.getElementById('report-timestamp').innerText = formatDate(report.generatedAt);
        document.getElementById('report-executive-summary').innerText = report.executiveSummary || 'No summary statement.';

        if (report.metrics) {
            document.getElementById('rep-total').innerText = report.metrics.totalTestCases;
            document.getElementById('rep-passed').innerText = report.metrics.passedTestCases;
            document.getElementById('rep-failed').innerText = report.metrics.failedTestCases;
            document.getElementById('rep-rate').innerText = `${report.metrics.passRatePercentage.toFixed(1)}%`;
        }

        // Render Failed Tests Table
        const failedBody = document.getElementById('report-failed-tests-body');
        if (report.criticalOrFailedTests && report.criticalOrFailedTests.length > 0) {
            failedBody.innerHTML = report.criticalOrFailedTests.map(tc => `
                <tr>
                    <td><strong>TC-${tc.id}</strong></td>
                    <td><strong>${escapeHtml(tc.title)}</strong></td>
                    <td>${escapeHtml(tc.moduleName)}</td>
                    <td>${renderPriorityText(tc.priority)}</td>
                    <td class="text-muted"><small>${escapeHtml(tc.actualResult || 'Failed during execution')}</small></td>
                </tr>
            `).join('');
        } else {
            failedBody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">All executed test cases are currently passing!</td></tr>';
        }

        // Render Active Defects Table
        const bugsBody = document.getElementById('report-bugs-body');
        if (report.activeBugs && report.activeBugs.length > 0) {
            bugsBody.innerHTML = report.activeBugs.map(b => `
                <tr>
                    <td><strong>BUG-${b.id}</strong></td>
                    <td><strong>${escapeHtml(b.title)}</strong></td>
                    <td>${renderSeverityBadge(b.severity)}</td>
                    <td>${renderBugStatusBadge(b.status)}</td>
                    <td>${escapeHtml(b.reportedBy)}</td>
                </tr>
            `).join('');
        } else {
            bugsBody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">No unresolved defects found.</td></tr>';
        }
    } catch (err) {
        console.error('Failed to load QA report:', err);
    }
}

// ===================================================================
// UI Helpers & Formatters
// ===================================================================
function openModal(id) {
    const modal = document.getElementById(id);
    if (modal) modal.classList.add('active');
}

function closeModal(id) {
    const modal = document.getElementById(id);
    if (modal) modal.classList.remove('active');
}

// Close modal when clicking backdrop
window.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal')) {
        e.target.classList.remove('active');
    }
});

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

function renderStatusBadge(status) {
    switch (status) {
        case 'PASSED': return '<span class="badge badge-passed">✓ PASSED</span>';
        case 'FAILED': return '<span class="badge badge-failed">✕ FAILED</span>';
        case 'PENDING':
        default: return '<span class="badge badge-pending">○ PENDING</span>';
    }
}

function renderExecutionBadge(status) {
    switch (status) {
        case 'PASSED': return '<span class="badge badge-passed">✓ PASSED</span>';
        case 'FAILED': return '<span class="badge badge-failed">✕ FAILED</span>';
        case 'BLOCKED': return '<span class="badge badge-blocked">⛔ BLOCKED</span>';
        default: return `<span class="badge">${status}</span>`;
    }
}

function renderPriorityText(priority) {
    switch (priority) {
        case 'CRITICAL': return '<span class="priority-critical">CRITICAL</span>';
        case 'HIGH': return '<span class="priority-high">HIGH</span>';
        case 'MEDIUM': return '<span class="priority-medium">MEDIUM</span>';
        case 'LOW': return '<span class="priority-low">LOW</span>';
        default: return priority;
    }
}

function renderSeverityBadge(severity) {
    return `<span class="badge severity-${severity ? severity.toLowerCase() : 'low'}">${severity}</span>`;
}

function renderBugStatusBadge(status) {
    const cls = status ? status.toLowerCase() : 'open';
    return `<span class="badge bug-${cls}">${status ? status.replace('_', ' ') : 'OPEN'}</span>`;
}

function formatDate(isoString) {
    if (!isoString) return '-';
    try {
        const d = new Date(isoString);
        return d.toLocaleDateString(undefined, {
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch {
        return isoString;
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

function escapeQuote(str) {
    if (!str) return '';
    return String(str).replace(/'/g, "\\'").replace(/"/g, '&quot;');
}
