document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('currentYear').textContent = new Date().getFullYear();

    const THEME_KEY = 'NavaTech_admin_theme';
    const htmlEl = document.documentElement;
    const themeToggleBtn = document.getElementById('themeToggleBtn');
    const themeIcon = document.getElementById('themeIcon');

    function syncThemeIcon() {
        const isDark = htmlEl.getAttribute('data-bs-theme') === 'dark';
        themeIcon.className = isDark ? 'bi bi-sun-fill fs-6 text-warning' : 'bi bi-moon-stars-fill fs-6';
    }
    syncThemeIcon();

    themeToggleBtn.addEventListener('click', () => {
        const next = htmlEl.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
        localStorage.setItem(THEME_KEY, next);
        htmlEl.setAttribute('data-bs-theme', next);
        syncThemeIcon();
    });

    const sidebar = document.getElementById('leftSidebar');
    const backdrop = document.getElementById('sidebarBackdrop');
    document.getElementById('mobileSidebarToggle').addEventListener('click', () => {
        sidebar.classList.add('show');
        backdrop.classList.add('show');
    });
    document.getElementById('closeMobileSidebar').addEventListener('click', () => {
        sidebar.classList.remove('show');
        backdrop.classList.remove('show');
    });
    backdrop.addEventListener('click', () => {
        sidebar.classList.remove('show');
        backdrop.classList.remove('show');
    });

    document.querySelectorAll('.sidebar-parent-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            btn.closest('.sidebar-parent').classList.toggle('expanded');
        });
    });

    const state = {
        section: 'users',
        page: 0,
        size: 10,
        sort: 'id,desc',
        search: '',
        enterpriseId: '',
        departmentId: '',
        status: ''
    };

    const sectionMeta = {
        users: {
            title: 'AppUsers Management',
            subtitle: 'Enable registered users, assign AppRoles, and configure unique Departments & DepartmentRoles.',
            createLabel: 'New AppUser',
            defaultSort: 'id,desc'
        },
        enterprises: {
            title: 'AppEnterprises Management',
            subtitle: 'Create, update, inspect, and manage enterprise tenants.',
            createLabel: 'New AppEnterprise',
            defaultSort: 'id,asc'
        },
        departments: {
            title: 'AppDepartments Management',
            subtitle: 'Manage organizational departments across all enterprises.',
            createLabel: 'New AppDepartment',
            defaultSort: 'id,asc'
        },
        departmentRoles: {
            title: 'AppDepartmentRoles Management',
            subtitle: 'Configure DepartmentHead, Supervisor, Reviewer, Approver, CaseEditor, and CaseWorker roles.',
            createLabel: 'New DepartmentRole',
            defaultSort: 'id,asc'
        },
        notifications: {
            title: 'AppNotifications & Activity Approvals',
            subtitle: 'Audit user registration events, enable accounts, and provision department permissions.',
            createLabel: 'Refresh Feed',
            defaultSort: 'createdAt,desc'
        }
    };

    function syncUrlParams() {
        const params = new URLSearchParams();
        params.set('section', state.section);
        params.set('page', String(state.page));
        params.set('size', String(state.size));
        params.set('sort', state.sort);
        if (state.search) params.set('search', state.search);
        if (state.enterpriseId) params.set('enterpriseId', state.enterpriseId);
        if (state.departmentId) params.set('departmentId', state.departmentId);
        if (state.status) params.set('status', state.status);
        window.history.replaceState({}, '', `${window.location.pathname}?${params.toString()}`);
    }

    function readUrlParams() {
        const params = new URLSearchParams(window.location.search);
        if (params.get('section') && sectionMeta[params.get('section')]) {
            state.section = params.get('section');
        }
        if (params.get('page')) state.page = Math.max(0, parseInt(params.get('page'), 10) || 0);
        if (params.get('size')) state.size = parseInt(params.get('size'), 10) || 10;
        if (params.get('sort')) state.sort = params.get('sort');
        if (params.get('search')) state.search = params.get('search');
        if (params.get('enterpriseId')) state.enterpriseId = params.get('enterpriseId');
        if (params.get('departmentId')) state.departmentId = params.get('departmentId');
        if (params.get('status')) state.status = params.get('status');
    }

    let cachedEnterprises = [];
    const userModalSelectedDepts = new Map();
    const userModalSelectedRoles = new Map();
    const notifModalSelectedDepts = new Map();
    const notifModalSelectedRoles = new Map();

    async function loadEnterpriseLookups() {
        const res = await fetch('/api/admin/lookups/enterprises');
        cachedEnterprises = await res.json();

        const targets = [
            { el: document.getElementById('filterEnterpriseSelect'), placeholder: 'All Enterprises' },
            { el: document.getElementById('userEnterpriseSelect'), placeholder: '-- Select AppEnterprise --' },
            { el: document.getElementById('deptEnterpriseSelect'), placeholder: '-- Select AppEnterprise --' },
            { el: document.getElementById('roleModalEnterpriseSelect'), placeholder: '-- Select AppEnterprise --' },
            { el: document.getElementById('notifEnterpriseSelect'), placeholder: '-- Select AppEnterprise --' }
        ];

        targets.forEach(({ el, placeholder }) => {
            if (!el) return;
            const current = el.value;
            el.innerHTML = `<option value="">${placeholder}</option>`;
            cachedEnterprises.forEach(item => {
                const opt = document.createElement('option');
                opt.value = item.id;
                opt.textContent = `${item.label} (${item.code})`;
                el.appendChild(opt);
            });
            if (current) el.value = current;
        });
    }

    async function fetchDepartmentsForEnterprise(enterpriseId) {
        if (!enterpriseId) return [];
        const res = await fetch(`/api/admin/lookups/enterprises/${enterpriseId}/departments`);
        return await res.json();
    }

    async function fetchRolesForDepartmentIds(deptIds) {
        if (!deptIds || deptIds.length === 0) return [];
        const query = deptIds.map(id => `departmentIds=${encodeURIComponent(id)}`).join('&');
        const res = await fetch(`/api/admin/lookups/department-roles?${query}`);
        return await res.json();
    }

    function renderChips(containerEl, mapObj, emptyText, onRemove) {
        if (mapObj.size === 0) {
            containerEl.innerHTML = `<span class="text-muted small">${emptyText}</span>`;
            return;
        }
        containerEl.innerHTML = '';
        mapObj.forEach((label, id) => {
            const chip = document.createElement('span');
            chip.className = 'selection-chip';
            chip.innerHTML = `<span>${escapeHtml(label)}</span><button type="button" aria-label="Remove">&times;</button>`;
            chip.querySelector('button').addEventListener('click', () => onRemove(id));
            containerEl.appendChild(chip);
        });
    }

    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    const userEnterpriseSelect = document.getElementById('userEnterpriseSelect');
    const userDeptPicker = document.getElementById('userDeptPicker');
    const addUserDeptBtn = document.getElementById('addUserDeptBtn');
    const userDeptRolePicker = document.getElementById('userDeptRolePicker');
    const addUserDeptRoleBtn = document.getElementById('addUserDeptRoleBtn');

    async function refreshUserModalCascadingDropdowns(clearSelections) {
        if (clearSelections) {
            userModalSelectedDepts.clear();
            userModalSelectedRoles.clear();
        }
        const entId = userEnterpriseSelect.value;
        if (!entId) {
            userDeptPicker.innerHTML = '<option value="">Select an AppEnterprise first...</option>';
            userDeptPicker.disabled = true;
            addUserDeptBtn.disabled = true;
            userDeptRolePicker.innerHTML = '<option value="">Add at least one AppDepartment first...</option>';
            userDeptRolePicker.disabled = true;
            addUserDeptRoleBtn.disabled = true;
        } else {
            const depts = await fetchDepartmentsForEnterprise(entId);
            userDeptPicker.innerHTML = '<option value="">-- Choose AppDepartment --</option>';
            depts.forEach(d => {
                const opt = document.createElement('option');
                opt.value = d.id;
                opt.textContent = `${d.label} (${d.code})`;
                userDeptPicker.appendChild(opt);
            });
            userDeptPicker.disabled = false;
            addUserDeptBtn.disabled = false;
        }

        await refreshUserRolePickerOptions();
        renderUserModalChips();
    }

    async function refreshUserRolePickerOptions() {
        const deptIds = Array.from(userModalSelectedDepts.keys());
        const roles = await fetchRolesForDepartmentIds(deptIds);
        const validRoleIds = new Set(roles.map(r => String(r.id)));
        Array.from(userModalSelectedRoles.keys()).forEach(roleId => {
            if (!validRoleIds.has(String(roleId))) {
                userModalSelectedRoles.delete(roleId);
            }
        });

        if (deptIds.length === 0) {
            userDeptRolePicker.innerHTML = '<option value="">Add at least one AppDepartment first...</option>';
            userDeptRolePicker.disabled = true;
            addUserDeptRoleBtn.disabled = true;
            return;
        }

        userDeptRolePicker.innerHTML = '<option value="">-- Choose AppDepartmentRole --</option>';
        roles.forEach(r => {
            const opt = document.createElement('option');
            opt.value = r.id;
            opt.textContent = `${r.parentName} -> ${r.label}`;
            userDeptRolePicker.appendChild(opt);
        });
        userDeptRolePicker.disabled = false;
        addUserDeptRoleBtn.disabled = false;
    }

    function renderUserModalChips() {
        renderChips(
            document.getElementById('selectedDeptsContainer'),
            userModalSelectedDepts,
            'No departments added yet.',
            async (id) => {
                userModalSelectedDepts.delete(id);
                await refreshUserRolePickerOptions();
                renderUserModalChips();
            }
        );
        renderChips(
            document.getElementById('selectedDeptRolesContainer'),
            userModalSelectedRoles,
            'No department roles added yet.',
            (id) => {
                userModalSelectedRoles.delete(id);
                renderUserModalChips();
            }
        );
    }

    userEnterpriseSelect.addEventListener('change', () => refreshUserModalCascadingDropdowns(true));

    addUserDeptBtn.addEventListener('click', async () => {
        const id = userDeptPicker.value;
        if (!id || userModalSelectedDepts.has(id)) return;
        const label = userDeptPicker.options[userDeptPicker.selectedIndex].textContent;
        userModalSelectedDepts.set(id, label);
        await refreshUserRolePickerOptions();
        renderUserModalChips();
    });

    addUserDeptRoleBtn.addEventListener('click', () => {
        const id = userDeptRolePicker.value;
        if (!id || userModalSelectedRoles.has(id)) return;
        const label = userDeptRolePicker.options[userDeptRolePicker.selectedIndex].textContent;
        userModalSelectedRoles.set(id, label);
        renderUserModalChips();
    });

    const notificationActionModal = new bootstrap.Modal(document.getElementById('notificationActionModal'));

    async function loadNotificationBell() {
        const res = await fetch('/api/admin/notifications/bell');
        if (!res.ok) return;
        const data = await res.json();
        const count = data.unreadCount || 0;

        const bellBadge = document.getElementById('notifBellBadge');
        const sideBadge = document.getElementById('sidebarNotifBadge');
        const kpiPending = document.getElementById('kpiPendingNotifs');

        bellBadge.textContent = count;
        bellBadge.classList.toggle('d-none', count === 0);
        sideBadge.textContent = count;
        kpiPending.textContent = count;

        const listEl = document.getElementById('notifBellList');
        if (!data.items || data.items.length === 0) {
            listEl.innerHTML = '<div class="text-center text-muted small py-3">No pending notifications</div>';
            return;
        }

        listEl.innerHTML = data.items.map(item => `
            <button type="button" class="dropdown-item rounded-3 py-2 text-wrap border-bottom notif-bell-item" data-id="${item.id}">
                <div class="d-flex justify-content-between align-items-center mb-1">
                    <span class="badge bg-warning-subtle text-warning-emphasis" style="font-size: 0.68rem;">${escapeHtml(item.type)}</span>
                    <small class="text-muted" style="font-size: 0.68rem;">#${item.id}</small>
                </div>
                <div class="fw-semibold small">${escapeHtml(item.title)}</div>
                <div class="text-muted" style="font-size: 0.74rem;">${escapeHtml(item.userEmail)}</div>
            </button>
        `).join('');

        listEl.querySelectorAll('.notif-bell-item').forEach(btn => {
            btn.addEventListener('click', () => openNotificationActionModal(btn.getAttribute('data-id')));
        });
    }

    document.getElementById('viewAllNotifsLink').addEventListener('click', () => {
        switchSection('notifications');
    });

    async function openNotificationActionModal(notifId) {
        document.getElementById('notifActionError').classList.add('d-none');
        const res = await fetch(`/api/admin/notifications?size=50`);
        const paged = await res.json();
        const notif = (paged.content || []).find(n => String(n.id) === String(notifId));
        if (!notif) return;

        const userRes = await fetch(`/api/admin/users/${notif.userId}`);
        const user = await userRes.json();

        document.getElementById('actionNotifId').value = notif.id;
        document.getElementById('notifModalTitle').textContent = notif.title;
        document.getElementById('notifModalMessage').textContent = notif.message;
        document.getElementById('notifModalUserEmail').textContent = `${user.fullName} (${user.email})`;
        document.getElementById('notifEnableUserSwitch').checked = true;
        document.getElementById('notifActionNotes').value = '';

        document.querySelectorAll('.notif-app-role-cb').forEach(cb => {
            cb.checked = (user.roles || []).includes(cb.value);
        });

        const entSelect = document.getElementById('notifEnterpriseSelect');
        entSelect.value = user.enterpriseId || '';

        notifModalSelectedDepts.clear();
        (user.departments || []).forEach(d => notifModalSelectedDepts.set(String(d.id), `${d.label} (${d.code})`));

        notifModalSelectedRoles.clear();
        (user.departmentRoles || []).forEach(r => notifModalSelectedRoles.set(String(r.id), `${r.parentName} -> ${r.label}`));

        await refreshNotifModalPickers();
        notificationActionModal.show();
    }

    async function refreshNotifModalPickers() {
        const entId = document.getElementById('notifEnterpriseSelect').value;
        const deptPicker = document.getElementById('notifDeptPicker');
        const rolePicker = document.getElementById('notifDeptRolePicker');

        const depts = await fetchDepartmentsForEnterprise(entId);
        deptPicker.innerHTML = '<option value="">-- Choose AppDepartment --</option>';
        depts.forEach(d => {
            const opt = document.createElement('option');
            opt.value = d.id;
            opt.textContent = `${d.label} (${d.code})`;
            deptPicker.appendChild(opt);
        });

        const deptIds = Array.from(notifModalSelectedDepts.keys());
        const roles = await fetchRolesForDepartmentIds(deptIds);
        rolePicker.innerHTML = '<option value="">-- Choose AppDepartmentRole --</option>';
        roles.forEach(r => {
            const opt = document.createElement('option');
            opt.value = r.id;
            opt.textContent = `${r.parentName} -> ${r.label}`;
            rolePicker.appendChild(opt);
        });

        renderChips(document.getElementById('notifSelectedDeptsContainer'), notifModalSelectedDepts, 'No departments selected.', async (id) => {
            notifModalSelectedDepts.delete(id);
            await refreshNotifModalPickers();
        });
        renderChips(document.getElementById('notifSelectedDeptRolesContainer'), notifModalSelectedRoles, 'No department roles selected.', async (id) => {
            notifModalSelectedRoles.delete(id);
            await refreshNotifModalPickers();
        });
    }

    document.getElementById('notifEnterpriseSelect').addEventListener('change', async () => {
        notifModalSelectedDepts.clear();
        notifModalSelectedRoles.clear();
        await refreshNotifModalPickers();
    });

    document.getElementById('notifAddDeptBtn').addEventListener('click', async () => {
        const picker = document.getElementById('notifDeptPicker');
        if (!picker.value || notifModalSelectedDepts.has(picker.value)) return;
        notifModalSelectedDepts.set(picker.value, picker.options[picker.selectedIndex].textContent);
        await refreshNotifModalPickers();
    });

    document.getElementById('notifAddDeptRoleBtn').addEventListener('click', async () => {
        const picker = document.getElementById('notifDeptRolePicker');
        if (!picker.value || notifModalSelectedRoles.has(picker.value)) return;
        notifModalSelectedRoles.set(picker.value, picker.options[picker.selectedIndex].textContent);
        await refreshNotifModalPickers();
    });

    async function submitNotificationAction(dismissOnly) {
        const notifId = document.getElementById('actionNotifId').value;
        const selectedRoles = Array.from(document.querySelectorAll('.notif-app-role-cb:checked')).map(cb => cb.value);

        const payload = {
            enableUser: document.getElementById('notifEnableUserSwitch').checked,
            dismissOnly,
            enterpriseId: document.getElementById('notifEnterpriseSelect').value ? Number(document.getElementById('notifEnterpriseSelect').value) : null,
            roles: selectedRoles,
            departmentIds: Array.from(notifModalSelectedDepts.keys()).map(Number),
            departmentRoleIds: Array.from(notifModalSelectedRoles.keys()).map(Number),
            actionNotes: document.getElementById('notifActionNotes').value.trim()
        };

        const res = await fetch(`/api/admin/notifications/${notifId}/action`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            const errBox = document.getElementById('notifActionError');
            errBox.textContent = data.message || 'Action failed.';
            errBox.classList.remove('d-none');
            return;
        }
        notificationActionModal.hide();
        await loadNotificationBell();
        await loadActiveTable();
    }

    document.getElementById('approveNotifBtn').addEventListener('click', () => submitNotificationAction(false));
    document.getElementById('dismissNotifBtn').addEventListener('click', () => submitNotificationAction(true));

    const tableHead = document.getElementById('dynamicTableHead');
    const tableBody = document.getElementById('dynamicTableBody');
    const paginationSummary = document.getElementById('paginationSummary');
    const paginationControls = document.getElementById('paginationControls');

    function configureFiltersForSection() {
        const meta = sectionMeta[state.section];
        document.getElementById('pageHeaderTitle').textContent = meta.title;
        document.getElementById('pageHeaderSubtitle').textContent = meta.subtitle;
        document.getElementById('primaryCreateLabel').textContent = meta.createLabel;
        document.getElementById('activeRouteText').textContent = `Governance / ${state.section}`;

        const entFilter = document.getElementById('filterEnterpriseSelect');
        const deptFilter = document.getElementById('filterDepartmentSelect');
        const statusFilter = document.getElementById('filterStatusSelect');

        entFilter.classList.toggle('d-none', !['users', 'departments', 'departmentRoles'].includes(state.section));
        deptFilter.classList.toggle('d-none', state.section !== 'departmentRoles');
        statusFilter.classList.toggle('d-none', state.section === 'departmentRoles');

        if (state.section === 'notifications') {
            statusFilter.innerHTML = `
                <option value="">All Statuses</option>
                <option value="ACTION_REQUIRED">Action Required</option>
                <option value="UNREAD">Unread</option>
                <option value="RESOLVED">Resolved</option>
                <option value="DISMISSED">Dismissed</option>
            `;
        } else {
            statusFilter.innerHTML = `
                <option value="">All Statuses</option>
                <option value="true">Enabled / Active</option>
                <option value="false">Disabled / Pending</option>
            `;
        }
        statusFilter.value = state.status;
    }

    async function loadActiveTable() {
        syncUrlParams();
        const params = new URLSearchParams({
            page: String(state.page),
            size: String(state.size),
            sort: state.sort
        });
        if (state.search) params.set('search', state.search);

        let endpoint = '';
        if (state.section === 'users') {
            endpoint = '/api/admin/users';
            if (state.enterpriseId) params.set('enterpriseId', state.enterpriseId);
            if (state.status) params.set('enabled', state.status);
        } else if (state.section === 'enterprises') {
            endpoint = '/api/admin/enterprises';
            if (state.status) params.set('active', state.status);
        } else if (state.section === 'departments') {
            endpoint = '/api/admin/departments';
            if (state.enterpriseId) params.set('enterpriseId', state.enterpriseId);
            if (state.status) params.set('active', state.status);
        } else if (state.section === 'departmentRoles') {
            endpoint = '/api/admin/department-roles';
            if (state.enterpriseId) params.set('enterpriseId', state.enterpriseId);
            if (state.departmentId) params.set('departmentId', state.departmentId);
        } else if (state.section === 'notifications') {
            endpoint = '/api/admin/notifications';
            if (state.status) params.set('status', state.status);
        }

        const res = await fetch(`${endpoint}?${params.toString()}`);
        const paged = await res.json();
        renderSectionTable(paged);
    }

    function renderSectionTable(paged) {
        const rows = paged.content || [];
        const pageMeta = paged.page || { number: 0, size: state.size, totalElements: rows.length, totalPages: 1 };

        if (state.section === 'users') {
            tableHead.innerHTML = `
                <tr>
                    <th class="sortable-th" data-sort="id">ID <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="firstName">User <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th>Enterprise</th>
                    <th>AppRoles</th>
                    <th>Departments &amp; Dept Roles</th>
                    <th class="sortable-th" data-sort="enabled">Enabled <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="text-end">Actions</th>
                </tr>`;
            tableBody.innerHTML = rows.length === 0
                ? '<tr><td colspan="7" class="text-center py-4 text-muted">No AppUsers found.</td></tr>'
                : rows.map(u => `
                    <tr>
                        <td class="fw-semibold text-primary">#${u.id}</td>
                        <td>
                            <div class="fw-semibold">${escapeHtml(u.fullName)}</div>
                            <small class="text-muted">${escapeHtml(u.email)}</small>
                        </td>
                        <td>${escapeHtml(u.enterpriseName)}</td>
                        <td>${(u.roles || []).map(r => `<span class="badge bg-primary-subtle text-primary-emphasis me-1">${escapeHtml(r)}</span>`).join('')}</td>
                        <td>
                            <div class="small">${(u.departments || []).map(d => `<span class="badge border text-body me-1 mb-1">${escapeHtml(d.label)}</span>`).join('') || '<span class="text-muted">None</span>'}</div>
                            <div class="small">${(u.departmentRoles || []).map(r => `<span class="badge bg-info-subtle text-info-emphasis me-1">${escapeHtml(r.label)}</span>`).join('')}</div>
                        </td>
                        <td>
                            <div class="form-check form-switch">
                                <input class="form-check-input toggle-user-enabled" type="checkbox" data-id="${u.id}" ${u.enabled ? 'checked' : ''}>
                            </div>
                        </td>
                        <td class="text-end text-nowrap">
                            <button class="btn btn-sm btn-outline-primary edit-user-btn" data-id="${u.id}"><i class="bi bi-pencil"></i></button>
                            <button class="btn btn-sm btn-outline-danger delete-entity-btn" data-type="users" data-id="${u.id}"><i class="bi bi-trash"></i></button>
                        </td>
                    </tr>`).join('');
        } else if (state.section === 'enterprises') {
            tableHead.innerHTML = `
                <tr>
                    <th class="sortable-th" data-sort="id">ID <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="code">Code <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="name">Name <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="region">Region <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th>Departments</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>`;
            tableBody.innerHTML = rows.length === 0
                ? '<tr><td colspan="7" class="text-center py-4 text-muted">No enterprises found.</td></tr>'
                : rows.map(e => `
                    <tr>
                        <td class="fw-semibold text-primary">#${e.id}</td>
                        <td><span class="badge border text-body">${escapeHtml(e.code)}</span></td>
                        <td class="fw-semibold">${escapeHtml(e.name)}</td>
                        <td class="text-muted small">${escapeHtml(e.region || '-')}</td>
                        <td>${e.departmentCount}</td>
                        <td><span class="badge ${e.active ? 'bg-success-subtle text-success-emphasis' : 'bg-secondary-subtle text-secondary-emphasis'} rounded-pill">${e.active ? 'Active' : 'Inactive'}</span></td>
                        <td class="text-end text-nowrap">
                            <button class="btn btn-sm btn-outline-primary edit-enterprise-btn" data-id="${e.id}"><i class="bi bi-pencil"></i></button>
                            <button class="btn btn-sm btn-outline-danger delete-entity-btn" data-type="enterprises" data-id="${e.id}"><i class="bi bi-trash"></i></button>
                        </td>
                    </tr>`).join('');
        } else if (state.section === 'departments') {
            tableHead.innerHTML = `
                <tr>
                    <th class="sortable-th" data-sort="id">ID <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="code">Code <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="name">Department <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th>AppEnterprise</th>
                    <th>Roles</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>`;
            tableBody.innerHTML = rows.length === 0
                ? '<tr><td colspan="7" class="text-center py-4 text-muted">No departments found.</td></tr>'
                : rows.map(d => `
                    <tr>
                        <td class="fw-semibold text-primary">#${d.id}</td>
                        <td><span class="badge border text-body">${escapeHtml(d.code)}</span></td>
                        <td class="fw-semibold">${escapeHtml(d.name)}</td>
                        <td>${escapeHtml(d.enterpriseName)}</td>
                        <td>${d.roleCount}</td>
                        <td><span class="badge ${d.active ? 'bg-success-subtle text-success-emphasis' : 'bg-secondary-subtle text-secondary-emphasis'} rounded-pill">${d.active ? 'Active' : 'Inactive'}</span></td>
                        <td class="text-end text-nowrap">
                            <button class="btn btn-sm btn-outline-primary edit-department-btn" data-id="${d.id}"><i class="bi bi-pencil"></i></button>
                            <button class="btn btn-sm btn-outline-danger delete-entity-btn" data-type="departments" data-id="${d.id}"><i class="bi bi-trash"></i></button>
                        </td>
                    </tr>`).join('');
        } else if (state.section === 'departmentRoles') {
            tableHead.innerHTML = `
                <tr>
                    <th class="sortable-th" data-sort="id">ID <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="roleTitle">Role Title <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="sortable-th" data-sort="roleType">Role Enum <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th>Department</th>
                    <th>Enterprise</th>
                    <th class="text-end">Actions</th>
                </tr>`;
            tableBody.innerHTML = rows.length === 0
                ? '<tr><td colspan="6" class="text-center py-4 text-muted">No department roles found.</td></tr>'
                : rows.map(r => `
                    <tr>
                        <td class="fw-semibold text-primary">#${r.id}</td>
                        <td class="fw-semibold">${escapeHtml(r.roleTitle)}</td>
                        <td><span class="badge bg-primary-subtle text-primary-emphasis">${escapeHtml(r.roleType)}</span></td>
                        <td>${escapeHtml(r.departmentName)}</td>
                        <td class="text-muted small">${escapeHtml(r.enterpriseName)}</td>
                        <td class="text-end text-nowrap">
                            <button class="btn btn-sm btn-outline-primary edit-dept-role-btn" data-id="${r.id}"><i class="bi bi-pencil"></i></button>
                            <button class="btn btn-sm btn-outline-danger delete-entity-btn" data-type="department-roles" data-id="${r.id}"><i class="bi bi-trash"></i></button>
                        </td>
                    </tr>`).join('');
        } else if (state.section === 'notifications') {
            tableHead.innerHTML = `
                <tr>
                    <th class="sortable-th" data-sort="id">ID <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th>Activity</th>
                    <th>User</th>
                    <th>Enterprise</th>
                    <th class="sortable-th" data-sort="status">Status <i class="bi bi-arrow-down-up sort-icon"></i></th>
                    <th class="text-end">Action</th>
                </tr>`;
            tableBody.innerHTML = rows.length === 0
                ? '<tr><td colspan="6" class="text-center py-4 text-muted">No notifications found.</td></tr>'
                : rows.map(n => `
                    <tr>
                        <td class="fw-semibold text-primary">#${n.id}</td>
                        <td>
                            <div class="fw-semibold">${escapeHtml(n.title)}</div>
                            <small class="text-muted">${escapeHtml(n.message)}</small>
                        </td>
                        <td>
                            <div>${escapeHtml(n.userFullName)}</div>
                            <small class="text-muted">${escapeHtml(n.userEmail)}</small>
                        </td>
                        <td>${escapeHtml(n.enterpriseName)}</td>
                        <td><span class="badge ${n.status === 'ACTION_REQUIRED' ? 'bg-danger-subtle text-danger-emphasis' : 'bg-success-subtle text-success-emphasis'} rounded-pill">${escapeHtml(n.status)}</span></td>
                        <td class="text-end">
                            <button class="btn btn-sm btn-primary review-notif-btn" data-id="${n.id}">
                                <i class="bi bi-sliders me-1"></i> Review &amp; Act
                            </button>
                        </td>
                    </tr>`).join('');
        }

        bindTableRowEvents();
        renderServerPagination(pageMeta);
    }

    function renderServerPagination(pageMeta) {
        const totalElements = pageMeta.totalElements || 0;
        const totalPages = Math.max(1, pageMeta.totalPages || 1);
        const currentPage = pageMeta.number || 0;
        const size = pageMeta.size || state.size;

        if (totalElements === 0) {
            paginationSummary.textContent = 'Showing 0 to 0 of 0 entries';
        } else {
            const start = currentPage * size + 1;
            const end = Math.min((currentPage + 1) * size, totalElements);
            paginationSummary.textContent = `Showing ${start} to ${end} of ${totalElements.toLocaleString()} entries`;
        }

        const maxVisibleMiddlePages = 3;
        const halfWindow = Math.floor(maxVisibleMiddlePages / 2);

        let windowStart = Math.max(1, currentPage - halfWindow);
        let windowEnd = Math.min(totalPages - 2, windowStart + maxVisibleMiddlePages - 1);
        windowStart = Math.max(1, windowEnd - maxVisibleMiddlePages + 1);

        let html = `
            <li class="page-item ${currentPage === 0 ? 'disabled' : ''}">
                <button class="page-link" data-page="0" title="First Page" aria-label="First Page">
                    <i class="bi bi-chevron-double-left"></i>
                </button>
            </li>
            <li class="page-item ${currentPage === 0 ? 'disabled' : ''}">
                <button class="page-link" data-page="${currentPage - 1}" title="Previous Page" aria-label="Previous Page">
                    <i class="bi bi-chevron-left"></i>
                </button>
            </li>`;

        // Page 1 button always visible (0-indexed page 0)
        html += `
            <li class="page-item ${currentPage === 0 ? 'active' : ''}">
                <button class="page-link" data-page="0">1</button>
            </li>`;

        if (windowStart > 1) {
            html += `<li class="page-item disabled"><span class="page-link">&hellip;</span></li>`;
        }

        for (let p = windowStart; p <= windowEnd; p++) {
            html += `
                <li class="page-item ${p === currentPage ? 'active' : ''}">
                    <button class="page-link" data-page="${p}">${p + 1}</button>
                </li>`;
        }

        if (windowEnd < totalPages - 2) {
            html += `<li class="page-item disabled"><span class="page-link">&hellip;</span></li>`;
        }

        if (totalPages > 1) {
            html += `
                <li class="page-item ${currentPage === totalPages - 1 ? 'active' : ''}">
                    <button class="page-link" data-page="${totalPages - 1}">${totalPages}</button>
                </li>`;
        }

        html += `
            <li class="page-item ${currentPage >= totalPages - 1 ? 'disabled' : ''}">
                <button class="page-link" data-page="${currentPage + 1}" title="Next Page" aria-label="Next Page">
                    <i class="bi bi-chevron-right"></i>
                </button>
            </li>
            <li class="page-item ${currentPage >= totalPages - 1 ? 'disabled' : ''}">
                <button class="page-link" data-page="${totalPages - 1}" title="Last Page" aria-label="Last Page">
                    <i class="bi bi-chevron-double-right"></i>
                </button>
            </li>`;

        paginationControls.innerHTML = html;
        paginationControls.querySelectorAll('button.page-link').forEach(btn => {
            btn.addEventListener('click', () => {
                const target = parseInt(btn.getAttribute('data-page'), 10);
                if (!Number.isNaN(target) && target >= 0 && target < totalPages && target !== state.page) {
                    state.page = target;
                    loadActiveTable();
                }
            });
        });
    }

    const userModal = new bootstrap.Modal(document.getElementById('userModal'));
    const enterpriseModal = new bootstrap.Modal(document.getElementById('enterpriseModal'));
    const departmentModal = new bootstrap.Modal(document.getElementById('departmentModal'));
    const departmentRoleModal = new bootstrap.Modal(document.getElementById('departmentRoleModal'));

    function bindTableRowEvents() {
        tableHead.querySelectorAll('.sortable-th').forEach(th => {
            th.addEventListener('click', () => {
                const field = th.getAttribute('data-sort');
                const [curField, curDir] = state.sort.split(',');
                const nextDir = curField === field && curDir === 'asc' ? 'desc' : 'asc';
                state.sort = `${field},${nextDir}`;
                state.page = 0;
                loadActiveTable();
            });
        });

        tableBody.querySelectorAll('.toggle-user-enabled').forEach(sw => {
            sw.addEventListener('change', async () => {
                const id = sw.getAttribute('data-id');
                await fetch(`/api/admin/users/${id}/enabled?enabled=${sw.checked}`, { method: 'PATCH' });
                await loadNotificationBell();
            });
        });

        tableBody.querySelectorAll('.edit-user-btn').forEach(btn => {
            btn.addEventListener('click', () => openUserModal(btn.getAttribute('data-id')));
        });

        tableBody.querySelectorAll('.edit-enterprise-btn').forEach(btn => {
            btn.addEventListener('click', () => openEnterpriseModal(btn.getAttribute('data-id')));
        });

        tableBody.querySelectorAll('.edit-department-btn').forEach(btn => {
            btn.addEventListener('click', () => openDepartmentModal(btn.getAttribute('data-id')));
        });

        tableBody.querySelectorAll('.edit-dept-role-btn').forEach(btn => {
            btn.addEventListener('click', () => openDepartmentRoleModal(btn.getAttribute('data-id')));
        });

        tableBody.querySelectorAll('.review-notif-btn').forEach(btn => {
            btn.addEventListener('click', () => openNotificationActionModal(btn.getAttribute('data-id')));
        });

        tableBody.querySelectorAll('.delete-entity-btn').forEach(btn => {
            btn.addEventListener('click', async () => {
                const type = btn.getAttribute('data-type');
                const id = btn.getAttribute('data-id');
                if (!confirm(`Are you sure you want to delete record #${id}?`)) return;
                await fetch(`/api/admin/${type}/${id}`, { method: 'DELETE' });
                await loadActiveTable();
            });
        });
    }

    async function openUserModal(id = null) {
        document.getElementById('userFormError').classList.add('d-none');
        document.getElementById('userForm').reset();
        document.getElementById('userId').value = id || '';
        document.getElementById('userModalTitle').textContent = id ? `Edit AppUser #${id}` : 'Create AppUser';
        document.getElementById('userPasswordHint').textContent = id ? '(Leave blank to keep current)' : '(Required)';

        userModalSelectedDepts.clear();
        userModalSelectedRoles.clear();

        if (id) {
            const res = await fetch(`/api/admin/users/${id}`);
            const u = await res.json();
            document.getElementById('userFirstName').value = u.firstName;
            document.getElementById('userLastName').value = u.lastName;
            document.getElementById('userEmail').value = u.email;
            document.getElementById('userEnabledSwitch').checked = u.enabled;
            document.querySelectorAll('.user-app-role-cb').forEach(cb => {
                cb.checked = (u.roles || []).includes(cb.value);
            });
            userEnterpriseSelect.value = u.enterpriseId || '';
            (u.departments || []).forEach(d => userModalSelectedDepts.set(String(d.id), `${d.label} (${d.code})`));
            (u.departmentRoles || []).forEach(r => userModalSelectedRoles.set(String(r.id), `${r.parentName} -> ${r.label}`));
            await refreshUserModalCascadingDropdowns(false);
        } else {
            document.getElementById('role_Viewer').checked = true;
            userEnterpriseSelect.value = '';
            await refreshUserModalCascadingDropdowns(true);
        }
        userModal.show();
    }

    document.getElementById('saveUserBtn').addEventListener('click', async () => {
        const id = document.getElementById('userId').value;
        const selectedRoles = Array.from(document.querySelectorAll('.user-app-role-cb:checked')).map(cb => cb.value);
        const payload = {
            firstName: document.getElementById('userFirstName').value.trim(),
            lastName: document.getElementById('userLastName').value.trim(),
            email: document.getElementById('userEmail').value.trim(),
            password: document.getElementById('userPassword').value || null,
            enterpriseId: userEnterpriseSelect.value ? Number(userEnterpriseSelect.value) : null,
            enabled: document.getElementById('userEnabledSwitch').checked,
            roles: selectedRoles,
            departmentIds: Array.from(userModalSelectedDepts.keys()).map(Number),
            departmentRoleIds: Array.from(userModalSelectedRoles.keys()).map(Number)
        };

        const res = await fetch(id ? `/api/admin/users/${id}` : '/api/admin/users', {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            const errEl = document.getElementById('userFormError');
            errEl.textContent = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
            errEl.classList.remove('d-none');
            return;
        }
        userModal.hide();
        await loadNotificationBell();
        await loadActiveTable();
    });

    async function openEnterpriseModal(id = null) {
        document.getElementById('enterpriseFormError').classList.add('d-none');
        document.getElementById('enterpriseForm').reset();
        document.getElementById('enterpriseId').value = id || '';
        document.getElementById('enterpriseModalTitle').textContent = id ? `Edit AppEnterprise #${id}` : 'Create AppEnterprise';
        if (id) {
            const res = await fetch(`/api/admin/enterprises/${id}`);
            const e = await res.json();
            document.getElementById('enterpriseName').value = e.name;
            document.getElementById('enterpriseCode').value = e.code;
            document.getElementById('enterpriseRegion').value = e.region || '';
            document.getElementById('enterpriseEmail').value = e.contactEmail || '';
            document.getElementById('enterpriseActive').checked = e.active;
        }
        enterpriseModal.show();
    }

    document.getElementById('saveEnterpriseBtn').addEventListener('click', async () => {
        const id = document.getElementById('enterpriseId').value;
        const payload = {
            name: document.getElementById('enterpriseName').value.trim(),
            code: document.getElementById('enterpriseCode').value.trim(),
            region: document.getElementById('enterpriseRegion').value.trim(),
            contactEmail: document.getElementById('enterpriseEmail').value.trim(),
            active: document.getElementById('enterpriseActive').checked
        };
        const res = await fetch(id ? `/api/admin/enterprises/${id}` : '/api/admin/enterprises', {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            const errEl = document.getElementById('enterpriseFormError');
            errEl.textContent = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
            errEl.classList.remove('d-none');
            return;
        }
        enterpriseModal.hide();
        await loadEnterpriseLookups();
        await loadActiveTable();
    });

    async function openDepartmentModal(id = null) {
        document.getElementById('departmentFormError').classList.add('d-none');
        document.getElementById('departmentForm').reset();
        document.getElementById('departmentId').value = id || '';
        document.getElementById('departmentModalTitle').textContent = id ? `Edit AppDepartment #${id}` : 'Create AppDepartment';
        if (id) {
            const res = await fetch(`/api/admin/departments/${id}`);
            const d = await res.json();
            document.getElementById('deptEnterpriseSelect').value = d.enterpriseId;
            document.getElementById('departmentName').value = d.name;
            document.getElementById('departmentCode').value = d.code;
            document.getElementById('departmentDescription').value = d.description || '';
            document.getElementById('departmentActive').checked = d.active;
        }
        departmentModal.show();
    }

    document.getElementById('saveDepartmentBtn').addEventListener('click', async () => {
        const id = document.getElementById('departmentId').value;
        const payload = {
            enterpriseId: Number(document.getElementById('deptEnterpriseSelect').value),
            name: document.getElementById('departmentName').value.trim(),
            code: document.getElementById('departmentCode').value.trim(),
            description: document.getElementById('departmentDescription').value.trim(),
            active: document.getElementById('departmentActive').checked
        };
        const res = await fetch(id ? `/api/admin/departments/${id}` : '/api/admin/departments', {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            const errEl = document.getElementById('departmentFormError');
            errEl.textContent = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
            errEl.classList.remove('d-none');
            return;
        }
        departmentModal.hide();
        await loadActiveTable();
    });

    async function populateRoleModalDepartments(enterpriseId, selectedDeptId = '') {
        const deptSel = document.getElementById('roleModalDepartmentSelect');
        const depts = await fetchDepartmentsForEnterprise(enterpriseId);
        deptSel.innerHTML = '<option value="">-- Select AppDepartment --</option>';
        depts.forEach(d => {
            const opt = document.createElement('option');
            opt.value = d.id;
            opt.textContent = `${d.label} (${d.code})`;
            deptSel.appendChild(opt);
        });
        if (selectedDeptId) deptSel.value = selectedDeptId;
    }

    document.getElementById('roleModalEnterpriseSelect').addEventListener('change', (e) => {
        populateRoleModalDepartments(e.target.value);
    });

    async function openDepartmentRoleModal(id = null) {
        document.getElementById('departmentRoleFormError').classList.add('d-none');
        document.getElementById('departmentRoleForm').reset();
        document.getElementById('departmentRoleId').value = id || '';
        document.getElementById('departmentRoleModalTitle').textContent = id ? `Edit AppDepartmentRole #${id}` : 'Create AppDepartmentRole';
        if (id) {
            const res = await fetch(`/api/admin/department-roles/${id}`);
            const r = await res.json();
            document.getElementById('roleModalEnterpriseSelect').value = r.enterpriseId;
            await populateRoleModalDepartments(r.enterpriseId, String(r.departmentId));
            document.getElementById('roleModalTypeSelect').value = r.roleType;
            document.getElementById('roleModalTitleInput').value = r.roleTitle;
            document.getElementById('roleModalDescriptionInput').value = r.description || '';
            document.getElementById('roleModalActiveSwitch').checked = r.active;
        } else {
            const defaultEnt = cachedEnterprises.length > 0 ? String(cachedEnterprises[0].id) : '';
            document.getElementById('roleModalEnterpriseSelect').value = defaultEnt;
            await populateRoleModalDepartments(defaultEnt);
        }
        departmentRoleModal.show();
    }

    document.getElementById('saveDepartmentRoleBtn').addEventListener('click', async () => {
        const id = document.getElementById('departmentRoleId').value;
        const payload = {
            departmentId: Number(document.getElementById('roleModalDepartmentSelect').value),
            roleType: document.getElementById('roleModalTypeSelect').value,
            roleTitle: document.getElementById('roleModalTitleInput').value.trim(),
            description: document.getElementById('roleModalDescriptionInput').value.trim(),
            active: document.getElementById('roleModalActiveSwitch').checked
        };
        const res = await fetch(id ? `/api/admin/department-roles/${id}` : '/api/admin/department-roles', {
            method: id ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            const errEl = document.getElementById('departmentRoleFormError');
            errEl.textContent = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
            errEl.classList.remove('d-none');
            return;
        }
        departmentRoleModal.hide();
        await loadActiveTable();
    });

    function switchSection(sectionKey) {
        state.section = sectionKey;
        state.page = 0;
        state.sort = sectionMeta[sectionKey].defaultSort;
        state.search = '';
        state.status = '';
        document.getElementById('tableSearchInput').value = '';
        document.getElementById('globalSearchInput').value = '';

        document.querySelectorAll('.sidebar-child-link').forEach(link => {
            const isMatch = link.getAttribute('data-section') === sectionKey;
            link.classList.toggle('active', isMatch);
            if (isMatch) {
                document.querySelectorAll('.sidebar-parent').forEach(p => p.classList.remove('has-active-child'));
                link.closest('.sidebar-parent').classList.add('has-active-child', 'expanded');
            }
        });

        configureFiltersForSection();
        loadActiveTable();
    }

    document.querySelectorAll('.sidebar-child-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            switchSection(link.getAttribute('data-section'));
            if (window.innerWidth < 992) {
                sidebar.classList.remove('show');
                backdrop.classList.remove('show');
            }
        });
    });

    document.getElementById('primaryCreateBtn').addEventListener('click', () => {
        if (state.section === 'users') openUserModal();
        else if (state.section === 'enterprises') openEnterpriseModal();
        else if (state.section === 'departments') openDepartmentModal();
        else if (state.section === 'departmentRoles') openDepartmentRoleModal();
        else loadActiveTable();
    });

    document.getElementById('refreshTableBtn').addEventListener('click', () => {
        loadNotificationBell();
        loadActiveTable();
    });

    let searchDebounce = null;
    function handleSearchInput(val) {
        clearTimeout(searchDebounce);
        searchDebounce = setTimeout(() => {
            state.search = val.trim();
            state.page = 0;
            loadActiveTable();
        }, 280);
    }

    document.getElementById('tableSearchInput').addEventListener('input', (e) => {
        document.getElementById('globalSearchInput').value = e.target.value;
        handleSearchInput(e.target.value);
    });
    document.getElementById('globalSearchInput').addEventListener('input', (e) => {
        document.getElementById('tableSearchInput').value = e.target.value;
        handleSearchInput(e.target.value);
    });

    document.getElementById('filterEnterpriseSelect').addEventListener('change', async (e) => {
        state.enterpriseId = e.target.value;
        state.departmentId = '';
        state.page = 0;

        const deptFilter = document.getElementById('filterDepartmentSelect');
        deptFilter.innerHTML = '<option value="">All Departments</option>';
        if (state.enterpriseId) {
            const depts = await fetchDepartmentsForEnterprise(state.enterpriseId);
            depts.forEach(d => {
                const opt = document.createElement('option');
                opt.value = d.id;
                opt.textContent = `${d.label} (${d.code})`;
                deptFilter.appendChild(opt);
            });
        }
        loadActiveTable();
    });

    document.getElementById('filterDepartmentSelect').addEventListener('change', (e) => {
        state.departmentId = e.target.value;
        state.page = 0;
        loadActiveTable();
    });

    document.getElementById('filterStatusSelect').addEventListener('change', (e) => {
        state.status = e.target.value;
        state.page = 0;
        loadActiveTable();
    });

    document.getElementById('pageSizeSelect').addEventListener('change', (e) => {
        state.size = parseInt(e.target.value, 10);
        state.page = 0;
        loadActiveTable();
    });

    (async function init() {
        readUrlParams();
        await loadEnterpriseLookups();
        if (state.enterpriseId) {
            document.getElementById('filterEnterpriseSelect').value = state.enterpriseId;
        }
        document.getElementById('tableSearchInput').value = state.search;
        document.getElementById('globalSearchInput').value = state.search;
        document.getElementById('pageSizeSelect').value = String(state.size);

        configureFiltersForSection();
        await Promise.all([loadNotificationBell(), loadActiveTable()]);
    })();
});
