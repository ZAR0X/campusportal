let user = null;

async function loadMyApplications() {
  const apps = await api('/applications/user/' + user.id);
  const tbody = document.querySelector('#myAppsTable tbody');
  tbody.innerHTML = apps.map(a => `
    <tr id="appRow-${a.id}">
      <td class="company">${escapeHtml(a.drive.company)}</td>
      <td class="role">${escapeHtml(a.drive.roleTitle)}</td>
      <td>${a.appliedOn}</td>
      <td class="status status-${a.status}" id="status-${a.id}"><span class="badge">${a.status}</span></td>
      <td><button class="btn-ghost btn-ghost--danger" id="withdrawBtn-${a.id}" onclick="withdraw(${a.id})">Withdraw</button></td>
    </tr>`).join('');
  document.getElementById('noApps').style.display = apps.length ? 'none' : 'block';
}

async function withdraw(id) {
  // JavaScript confirm alert (Selenium alert handling)
  if (!confirm('Are you sure you want to withdraw this application?')) return;
  const msg = document.getElementById('appsMsg');
  try {
    await api('/applications/' + id, { method: 'DELETE' });
    msg.className = 'success';
    msg.textContent = 'Application withdrawn';
    await loadMyApplications();
  } catch (err) {
    msg.className = 'error';
    msg.textContent = err.message;
  }
}

(async () => {
  user = await requireRole('STUDENT');
  if (user) loadMyApplications();
})();
