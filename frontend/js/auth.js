// Shared helpers + login/register logic.
// The browser keeps ONLY a random session token. Who the user is and what role they have
// always comes from the server (GET /api/auth/me), which reads it from the database.
// Local dev (localhost / 127.0.0.1) talks to the local backend; the deployed site talks to Render.
// If you rename the Render service, change the production URL here.
const API_LOCAL = 'http://localhost:8080/api';
const API_PROD = 'https://campusportal-api.onrender.com/api';
const API = ['localhost', '127.0.0.1'].includes(location.hostname) ? API_LOCAL : API_PROD;

function getToken() {
  return localStorage.getItem('token');
}

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (token) headers['Authorization'] = 'Bearer ' + token;
  const res = await fetch(API + path, { ...options, headers });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (res.status === 401 && token) {
    // Session missing or expired on the server: back to login
    localStorage.removeItem('token');
    window.top.location.href = 'index.html';
  }
  if (!res.ok) throw new Error(data && data.message ? data.message : 'Request failed');
  return data;
}

// Asks the server who is logged in. Redirects if not logged in or the role does not match.
async function requireRole(role) {
  if (!getToken()) { window.location.href = 'index.html'; return null; }
  let user;
  try {
    user = await api('/auth/me');
  } catch (err) {
    window.location.href = 'index.html';
    return null;
  }
  if (role && user.role !== role) {
    window.location.href = user.role === 'ADMIN' ? 'admin.html' : 'drives.html';
    return null;
  }
  const welcome = document.getElementById('welcomeUser');
  if (welcome) welcome.textContent = user.name;
  const avatar = document.getElementById('userAvatar');
  if (avatar) avatar.textContent = user.name.split(' ').map(w => w[0]).slice(0, 2).join('').toUpperCase();
  const logout = document.getElementById('logoutBtn');
  if (logout) logout.addEventListener('click', async () => {
    try { await api('/auth/logout', { method: 'POST' }); } catch (e) { /* already logged out */ }
    localStorage.removeItem('token');
    window.location.href = 'index.html';
  });
  return user;
}

function escapeHtml(s) {
  return String(s ?? '').replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

// ---- Login page ----
const loginForm = document.getElementById('loginForm');
if (loginForm) {
  loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const error = document.getElementById('loginError');
    error.textContent = '';
    try {
      const result = await api('/auth/login', {
        method: 'POST',
        body: JSON.stringify({
          email: document.getElementById('loginEmail').value,
          password: document.getElementById('loginPassword').value
        })
      });
      localStorage.setItem('token', result.token);
      window.location.href = result.user.role === 'ADMIN' ? 'admin.html' : 'drives.html';
    } catch (err) {
      error.textContent = err.message;
    }
  });
}

// ---- Register page ----
const registerForm = document.getElementById('registerForm');
if (registerForm) {
  registerForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const msg = document.getElementById('regMsg');
    msg.className = 'error';
    msg.textContent = '';
    const name = document.getElementById('regName').value.trim();
    const email = document.getElementById('regEmail').value.trim();
    const password = document.getElementById('regPassword').value;
    const branch = document.getElementById('regBranch').value;
    if (!name || !email || !password || !branch) { msg.textContent = 'Please fill in all fields'; return; }
    if (password.length < 6) { msg.textContent = 'Password must be at least 6 characters'; return; }
    if (!document.getElementById('regTerms').checked) { msg.textContent = 'Please accept the terms'; return; }
    try {
      await api('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ name, email, password, branch })
      });
      msg.className = 'success';
      msg.textContent = 'Registration successful. Please log in.';
      registerForm.reset();
    } catch (err) {
      msg.textContent = err.message;
    }
  });
}
