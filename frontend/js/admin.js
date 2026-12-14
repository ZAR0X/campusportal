
async function loadDrives() {
  const drives = await api('/drives');
  document.querySelector('#adminDrivesTable tbody').innerHTML = drives.map(d => `
    <tr id="adminDriveRow-${d.id}">
      <td>${d.id}</td><td class="company">${escapeHtml(d.company)}</td><td>${escapeHtml(d.roleTitle)}</td>
      <td>${escapeHtml(d.branch)}</td><td>${d.packageLpa}</td><td>${d.lastDate}</td>
    </tr>`).join('');

  const select = document.getElementById('applicantDriveSelect');
  const current = select.value;
  select.innerHTML = '<option value="">-- Select drive --</option>' + drives.map(d =>
    `<option value="${d.id}">${escapeHtml(d.company)} - ${escapeHtml(d.roleTitle)}</option>`).join('');
  select.value = current;
}

async function loadApplicants() {
  const driveId = document.getElementById('applicantDriveSelect').value;
  const tbody = document.querySelector('#applicantsTable tbody');
  if (!driveId) { tbody.innerHTML = ''; return; }
  const apps = await api('/applications/drive/' + driveId);
  tbody.innerHTML = apps.length ? apps.map(a => `
    <tr id="applicantRow-${a.id}">
      <td class="student">${escapeHtml(a.user.name)}</td>
      <td>${escapeHtml(a.user.email)}</td>
      <td>${escapeHtml(a.user.branch)}</td>
      <td>${a.appliedOn}</td>
      <td class="status status-${a.status}" id="appStatus-${a.id}"><span class="badge">${a.status}</span></td>
      <td>${a.status === 'APPLIED'
        ? `<button class="btn-ghost btn-ghost--ok" id="shortlistBtn-${a.id}" onclick="shortlist(${a.id})">Shortlist</button>`
        : '<span class="muted">—</span>'}</td>
    </tr>`).join('')
    : '<tr><td colspan="6" class="muted" id="noApplicants">No applicants yet</td></tr>';
}

async function shortlist(id) {
  const msg = document.getElementById('applicantsMsg');
  try {
    await api('/applications/' + id + '/status', { method: 'PUT', body: JSON.stringify({ status: 'SHORTLISTED' }) });
    msg.className = 'success';
    msg.textContent = 'Applicant shortlisted';
    await loadApplicants();
  } catch (err) {
    msg.className = 'error';
    msg.textContent = err.message;
  }
}

document.getElementById('addDriveForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const msg = document.getElementById('adminMsg');
  const drive = {
    company: document.getElementById('driveCompany').value.trim(),
    roleTitle: document.getElementById('driveRole').value.trim(),
    branch: document.getElementById('driveBranch').value,
    packageLpa: parseFloat(document.getElementById('drivePackage').value),
    lastDate: document.getElementById('driveLastDate').value,
    description: document.getElementById('driveDescription').value.trim()
  };
  if (!drive.company || !drive.roleTitle || !drive.branch || isNaN(drive.packageLpa) || !drive.lastDate) {
    msg.className = 'error';
    msg.textContent = 'Please fill in all required fields';
    return;
  }
  try {
    await api('/drives', { method: 'POST', body: JSON.stringify(drive) });
    msg.className = 'success';
    msg.textContent = 'Drive added successfully';
    e.target.reset();
    await loadDrives();
  } catch (err) {
    msg.className = 'error';
    msg.textContent = err.message;
  }
});

(async () => {
  const user = await requireRole('ADMIN');
  if (!user) return;
  document.getElementById('applicantDriveSelect').addEventListener('change', loadApplicants);
  loadDrives();
})();
