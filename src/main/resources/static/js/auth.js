document.addEventListener('DOMContentLoaded', () => {
    const THEME_KEY = 'NavaTech_admin_theme';
    const htmlEl = document.documentElement;
    const themeToggleBtn = document.getElementById('themeToggleBtn');
    const themeIcon = document.getElementById('themeIcon');

    function syncThemeIcon() {
        if (!themeIcon) return;
        const isDark = htmlEl.getAttribute('data-bs-theme') === 'dark';
        themeIcon.className = isDark ? 'bi bi-sun-fill text-warning' : 'bi bi-moon-stars-fill';
    }
    syncThemeIcon();

    if (themeToggleBtn) {
        themeToggleBtn.addEventListener('click', () => {
            const next = htmlEl.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
            localStorage.setItem(THEME_KEY, next);
            htmlEl.setAttribute('data-bs-theme', next);
            syncThemeIcon();
        });
    }

    const registerForm = document.getElementById('publicRegisterForm');
    if (!registerForm) return;

    const entSelect = document.getElementById('regEnterpriseSelect');
    const deptSelect = document.getElementById('regDepartmentSelect');
    const alertBox = document.getElementById('registerAlert');
    const submitBtn = document.getElementById('regSubmitBtn');

    function showAlert(type, message) {
        alertBox.className = `alert alert-${type} py-2 small rounded-3`;
        alertBox.textContent = message;
        alertBox.classList.remove('d-none');
    }

    fetch('/api/public/enterprises')
        .then(res => res.json())
        .then(items => {
            items.forEach(item => {
                const opt = document.createElement('option');
                opt.value = item.id;
                opt.textContent = `${item.label} (${item.code})`;
                entSelect.appendChild(opt);
            });
        });

    entSelect.addEventListener('change', () => {
        const enterpriseId = entSelect.value;
        deptSelect.innerHTML = '<option value="">Loading departments...</option>';
        deptSelect.disabled = true;

        if (!enterpriseId) {
            deptSelect.innerHTML = '<option value="">Select Enterprise first...</option>';
            return;
        }

        fetch(`/api/public/enterprises/${enterpriseId}/departments`)
            .then(res => res.json())
            .then(items => {
                deptSelect.innerHTML = '<option value="">-- Optional: Select Preferred Department --</option>';
                items.forEach(item => {
                    const opt = document.createElement('option');
                    opt.value = item.id;
                    opt.textContent = `${item.label} (${item.code})`;
                    deptSelect.appendChild(opt);
                });
                deptSelect.disabled = false;
            });
    });

    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        alertBox.classList.add('d-none');
        submitBtn.disabled = true;

        const payload = {
            firstName: document.getElementById('regFirstName').value.trim(),
            lastName: document.getElementById('regLastName').value.trim(),
            email: document.getElementById('regEmail').value.trim(),
            password: document.getElementById('regPassword').value,
            enterpriseId: entSelect.value ? Number(entSelect.value) : null,
            requestedDepartmentId: deptSelect.value ? Number(deptSelect.value) : null
        };

        try {
            const response = await fetch('/api/public/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const data = await response.json();
            if (!response.ok) {
                const details = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
                showAlert('danger', details || 'Registration failed.');
            } else {
                registerForm.reset();
                deptSelect.disabled = true;
                showAlert('success', 'Registration submitted! An AppAdmin has been notified and will enable your account shortly.');
            }
        } catch (err) {
            showAlert('danger', 'Network error while submitting registration.');
        } finally {
            submitBtn.disabled = false;
        }
    });
});
