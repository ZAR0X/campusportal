let user = null;
let appliedDriveIds = new Set();

async function loadCompanies() {
  const drives = await api('/drives');
  const select = document.getElementById('companyFilter');
  [...new Set(drives.map(d => d.company))].sort().forEach(c => {
    const opt = document.createElement('option');
    opt.value = c;
    opt.textContent = c;
    select.appendChild(opt);
  });
}

async function loadDrives() {
  const params = new URLSearchParams();
  const branch = document.getElementById('branchFilter').value;
  const company = document.getElementById('companyFilter').value;
  if (branch) params.append('branch', branch);
  if (company) params.append('company', company);

  const [drives, myApps] = await Promise.all([
    api('/drives?' + params.toString()),
    api('/applications/user/' + user.id)
  ]);
  appliedDriveIds = new Set(myApps.map(a => a.drive.id));

  const tbody = document.querySelector('#drivesTable tbody');
  tbody.innerHTML = drives.map(d => `
    <tr id="driveRow-${d.id}" class="drive-row">
      <td class="company">${escapeHtml(d.company)}</td>
      <td class="role">${escapeHtml(d.roleTitle)}</td>
      <td class="branch">${escapeHtml(d.branch)}</td>
      <td class="package">${d.packageLpa}</td>
      <td class="lastDate">${d.lastDate}</td>
      <td>
        <div class="actions">
        ${appliedDriveIds.has(d.id)
          ? `<button class="btn btn--sm" id="applyBtn-${d.id}" disabled>Applied</button>`
          : d.branch !== user.branch
            ? `<button class="btn btn--sm" id="applyBtn-${d.id}" disabled title="Open to ${escapeHtml(d.branch)} only">Not eligible</button>`
            : `<button class="btn btn--sm" id="applyBtn-${d.id}" onclick="applyToDrive(${d.id})">Apply</button>`}
        <button class="btn-ghost" id="jdBtn-${d.id}" onclick="showJd(${d.id})">View JD</button>
        <a href="company.html?driveId=${d.id}" target="_blank" class="btn-ghost" id="companyLink-${d.id}">Company</a>
        <a href="#" class="row-action" id="quickLink-${d.id}" onclick="showJd(${d.id}); return false;">Quick view</a>
        </div>
      </td>
    </tr>`).join('');
  document.getElementById('driveCount').textContent = drives.length;
}

async function applyToDrive(driveId) {
  const msg = document.getElementById('drivesMsg');
  try {
    await api('/applications', { method: 'POST', body: JSON.stringify({ driveId }) });
    msg.className = 'success';
    msg.textContent = 'Applied successfully';
    await loadDrives();
  } catch (err) {
    msg.className = 'error';
    msg.textContent = err.message;
  }
}

function showJd(driveId) {
  document.getElementById('jdFrame').src = 'jd.html?driveId=' + driveId;
}

(async () => {
  user = await requireRole('STUDENT');
  if (!user) return;
  document.getElementById('branchFilter').addEventListener('change', loadDrives);
  document.getElementById('companyFilter').addEventListener('change', loadDrives);
  loadCompanies();
  loadDrives();
})();
