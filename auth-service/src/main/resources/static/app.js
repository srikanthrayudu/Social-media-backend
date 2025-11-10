// Auth Service SPA

// Elements
const els = {
  tabs: Array.from(document.querySelectorAll('.tab')),
  sections: {
    register: document.getElementById('tab-register'),
    login: document.getElementById('tab-login'),
    passkey: document.getElementById('tab-passkey'),
    profile: document.getElementById('tab-profile'),
    reset: document.getElementById('tab-reset'),
  },
  // Register
  formRegister: document.getElementById('form-register'),
  regUsername: document.getElementById('reg-username'),
  regEmail: document.getElementById('reg-email'),
  regPassword: document.getElementById('reg-password'),
  registerResult: document.getElementById('register-result'),
  // Login
  formLogin: document.getElementById('form-login'),
  loginUsername: document.getElementById('login-username'),
  loginPassword: document.getElementById('login-password'),
  loginResult: document.getElementById('login-result'),
  tokenView: document.getElementById('token-view'),
  btnCopyToken: document.getElementById('btn-copy-token'),
  btnClearToken: document.getElementById('btn-clear-token'),
  // Forgot
  formForgot: document.getElementById('form-forgot'),
  forgotEmail: document.getElementById('forgot-email'),
  forgotResult: document.getElementById('forgot-result'),
  // Reset
  resetTabBtn: document.getElementById('tab-reset-btn'),
  formReset: document.getElementById('form-reset'),
  resetToken: document.getElementById('reset-token'),
  resetPassword: document.getElementById('reset-password'),
  resetResult: document.getElementById('reset-result'),
  // Passkey
  webauthnUsername: document.getElementById('webauthn-username'),
  webauthnEmail: document.getElementById('webauthn-email'),
  btnPasskeyRegister: document.getElementById('btn-passkey-register'),
  btnPasskeyLogin: document.getElementById('btn-passkey-login'),
  webauthnResult: document.getElementById('webauthn-result'),
  webauthnSupport: document.getElementById('webauthn-support'),
  // Profile
  btnMe: document.getElementById('btn-me'),
  btnLogout: document.getElementById('btn-logout'),
  meResult: document.getElementById('me-result'),
  // Toast
  toastHost: document.getElementById('toast-host'),
};

// Token storage
const tokenKey = 'jwt';
function setToken(t) {
  if (t) localStorage.setItem(tokenKey, t);
  else localStorage.removeItem(tokenKey);
  renderToken();
}
function getToken() {
  return localStorage.getItem(tokenKey);
}
function renderToken() {
  if (els.tokenView) els.tokenView.textContent = getToken() || '(none)';
}

// Tabs
function switchTab(name) {
  Object.entries(els.sections).forEach(([k, sec]) => {
    if (!sec) return;
    sec.classList.toggle('hidden', k !== name);
  });
  els.tabs.forEach((t) => {
    const active = t.dataset.tab === name;
    t.classList.toggle('active', active);
    t.setAttribute('aria-selected', String(active));
    if (t.dataset.tab === 'reset') t.classList.toggle('hidden', name !== 'reset');
  });
  localStorage.setItem('activeTab', name);
}
function initTabs() {
  els.tabs.forEach((t) => t.addEventListener('click', () => switchTab(t.dataset.tab)));
  const url = new URL(window.location.href);
  const token = url.searchParams.get('token');
  if (token && els.resetToken) {
    els.resetToken.value = token;
    switchTab('reset');
  } else {
    const saved = localStorage.getItem('activeTab');
    switchTab(saved && els.sections[saved] ? saved : 'register');
  }
}

// Toasts
function toast(msg, type = 'info', timeout = 3000) {
  const el = document.createElement('div');
  el.className = `toast ${type}`;
  el.textContent = msg;
  els.toastHost.appendChild(el);
  setTimeout(() => {
    el.classList.add('hide');
    setTimeout(() => el.remove(), 400);
  }, timeout);
}

// API helper
async function api(path, { method = 'GET', json, auth = false } = {}) {
  const headers = {};
  if (json !== undefined) headers['Content-Type'] = 'application/json';
  if (auth && getToken()) headers['Authorization'] = `Bearer ${getToken()}`;
  const res = await fetch(path, { method, headers, body: json !== undefined ? JSON.stringify(json) : undefined });
  const text = await res.text();
  let data;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }
  if (!res.ok) throw new Error(typeof data === 'string' ? data : JSON.stringify(data));
  return data;
}

// Result helper
function showResult(el, data, isError = false) {
  if (!el) return;
  el.textContent = typeof data === 'string' ? data : JSON.stringify(data, null, 2);
  el.classList.toggle('error', !!isError);
}

// Base64URL helpers
function bufferToBase64url(buf) {
  const bytes = new Uint8Array(buf);
  let binary = '';
  for (let i = 0; i < bytes.byteLength; i++) binary += String.fromCharCode(bytes[i]);
  const b64 = btoa(binary);
  return b64.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}
function base64urlToBuffer(b64url) {
  const pad = (s) => s + '==='.slice((s.length + 3) % 4);
  const b64 = pad(b64url.replace(/-/g, '+').replace(/_/g, '/'));
  const binary = atob(b64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes.buffer;
}

// WebAuthn mapping
function toPublicKeyCredentialCreationOptions(opts) {
  return {
    ...opts,
    challenge: base64urlToBuffer(opts.challenge),
    user: { ...opts.user, id: base64urlToBuffer(opts.user.id) },
  };
}
function toPublicKeyCredentialRequestOptions(opts) {
  return {
    ...opts,
    challenge: base64urlToBuffer(opts.challenge),
    allowCredentials: (opts.allowCredentials || []).map((c) => ({ ...c, id: base64urlToBuffer(c.id) })),
  };
}
function credentialToJSON(cred) {
  if (!cred) return null;
  const json = { id: cred.id, type: cred.type, rawId: bufferToBase64url(cred.rawId) };
  if (cred.response) {
    json.response = {};
    const r = cred.response;
    if (r.clientDataJSON) json.response.clientDataJSON = bufferToBase64url(r.clientDataJSON);
    if (r.attestationObject) json.response.attestationObject = bufferToBase64url(r.attestationObject);
    if (r.authenticatorData) json.response.authenticatorData = bufferToBase64url(r.authenticatorData);
    if (r.signature) json.response.signature = bufferToBase64url(r.signature);
    if (r.userHandle) json.response.userHandle = bufferToBase64url(r.userHandle);
  }
  if (cred.authenticatorAttachment) json.authenticatorAttachment = cred.authenticatorAttachment;
  return json;
}

// Forms: Register
els.formRegister.addEventListener('submit', async (e) => {
  e.preventDefault();
  const username = els.regUsername.value.trim();
  const email = els.regEmail.value.trim();
  const password = els.regPassword.value;
  if (!username || !email || !password) {
    toast('Please fill all fields', 'warn');
    return;
  }
  showResult(els.registerResult, '');
  const btn = e.submitter || els.formRegister.querySelector('button[type="submit"]');
  btn.disabled = true;
  try {
    const data = await api('/api/auth/register', { method: 'POST', json: { username, email, password } });
    showResult(els.registerResult, data);
    toast('Account created. You can login now.', 'success');
    switchTab('login');
    els.loginUsername.value = username;
    els.loginPassword.focus();
  } catch (err) {
    showResult(els.registerResult, err.message, true);
    toast('Registration failed', 'error');
  } finally {
    btn.disabled = false;
  }
});

// Forms: Login
els.formLogin.addEventListener('submit', async (e) => {
  e.preventDefault();
  const loginId = els.loginUsername.value.trim();
  const password = els.loginPassword.value;
  if (!loginId || !password) {
    toast('Enter username/email and password', 'warn');
    return;
  }
  showResult(els.loginResult, '');
  const btn = e.submitter || els.formLogin.querySelector('button[type="submit"]');
  btn.disabled = true;
  try {
    const isEmail = loginId.includes('@');
    const payload = isEmail ? { email: loginId, password } : { username: loginId, password };
    const data = await api('/api/auth/login', { method: 'POST', json: payload });
    setToken(data.token);
    showResult(els.loginResult, 'Logged in');
    toast('Logged in', 'success');
    switchTab('profile');
  } catch (err) {
    showResult(els.loginResult, err.message, true);
    toast('Login failed', 'error');
  } finally {
    btn.disabled = false;
  }
});

// Forgot password
if (els.formForgot) {
  els.formForgot.addEventListener('submit', async (e) => {
    e.preventDefault();
    const email = els.forgotEmail.value.trim();
    if (!email) { toast('Enter your email', 'warn'); return; }
    showResult(els.forgotResult, '');
    const btn = e.submitter || els.formForgot.querySelector('button[type="submit"]');
    btn.disabled = true;
    try {
      await api('/api/auth/forgot-password', { method: 'POST', json: { email } });
      showResult(els.forgotResult, 'If an account exists for this email, a reset link has been sent.');
      toast('Reset link sent (check server logs in dev).', 'success');
    } catch (err) {
      showResult(els.forgotResult, err.message, true);
      toast('Request failed', 'error');
    } finally {
      btn.disabled = false;
    }
  });
}

// Reset password
if (els.formReset) {
  els.formReset.addEventListener('submit', async (e) => {
    e.preventDefault();
    const token = els.resetToken.value.trim();
    const newPassword = els.resetPassword.value;
    if (!token || !newPassword) { toast('Provide token and new password', 'warn'); return; }
    showResult(els.resetResult, '');
    const btn = e.submitter || els.formReset.querySelector('button[type="submit"]');
    btn.disabled = true;
    try {
      await api('/api/auth/reset-password', { method: 'POST', json: { token, newPassword } });
      showResult(els.resetResult, 'Password updated. You can now login.');
      toast('Password updated', 'success');
      // Clear token param from URL
      const url = new URL(window.location.href);
      url.searchParams.delete('token');
      history.replaceState({}, '', url);
      switchTab('login');
    } catch (err) {
      showResult(els.resetResult, err.message, true);
      toast('Reset failed', 'error');
    } finally {
      btn.disabled = false;
    }
  });
}

// Token tools
els.btnCopyToken.addEventListener('click', async () => {
  const t = getToken();
  if (!t) { toast('No token to copy', 'warn'); return; }
  try { await navigator.clipboard.writeText(t); toast('Token copied', 'success'); } catch { toast('Copy failed', 'error'); }
});
els.btnClearToken.addEventListener('click', () => { setToken(null); toast('Token cleared', 'success'); });

// Profile: Me + Logout
els.btnMe.addEventListener('click', async () => {
  showResult(els.meResult, '');
  try {
    const me = await api('/api/auth/me', { auth: true });
    showResult(els.meResult, me);
  } catch (err) {
    showResult(els.meResult, err.message, true);
    toast('Request failed', 'error');
  }
});
els.btnLogout.addEventListener('click', () => {
  setToken(null);
  showResult(els.meResult, 'Logged out.');
  toast('Logged out', 'success');
  switchTab('login');
});

// WebAuthn support
const webauthnSupported = !!window.PublicKeyCredential;
if (!webauthnSupported) {
  els.webauthnSupport.textContent = 'WebAuthn not supported in this browser.';
  els.btnPasskeyLogin.disabled = true;
  els.btnPasskeyRegister.disabled = true;
} else {
  els.webauthnSupport.textContent = 'WebAuthn supported.';
}

// Passkey Register
els.btnPasskeyRegister.addEventListener('click', async () => {
  const username = els.webauthnUsername.value.trim();
  const email = els.webauthnEmail.value.trim();
  if (!username && !email) { toast('Enter a username or email', 'warn'); return; }
  els.btnPasskeyRegister.disabled = true;
  showResult(els.webauthnResult, '');
  try {
    const options = await api('/api/webauthn/register/options', { method: 'POST', json: { username, email } });
    const publicKey = toPublicKeyCredentialCreationOptions(options);
    const cred = await navigator.credentials.create({ publicKey });
    const attestationResponse = credentialToJSON(cred);
    const res = await api('/api/webauthn/register/complete', { method: 'POST', json: { username, email, attestationResponse } });
    showResult(els.webauthnResult, res);
    toast('Passkey registered', 'success');
  } catch (err) {
    showResult(els.webauthnResult, err.message, true);
    toast('Passkey registration failed', 'error');
  } finally {
    els.btnPasskeyRegister.disabled = false;
  }
});

// Passkey Login
els.btnPasskeyLogin.addEventListener('click', async () => {
  const username = els.webauthnUsername.value.trim();
  const email = els.webauthnEmail.value.trim();
  if (!username && !email) { toast('Enter a username or email', 'warn'); return; }
  els.btnPasskeyLogin.disabled = true;
  showResult(els.webauthnResult, '');
  try {
    const options = await api('/api/webauthn/authenticate/options', { method: 'POST', json: { username, email } });
    const publicKey = toPublicKeyCredentialRequestOptions(options);
    const cred = await navigator.credentials.get({ publicKey });
    const assertionResponse = credentialToJSON(cred);
    const res = await api('/api/webauthn/authenticate/complete', { method: 'POST', json: { username, email, assertionResponse } });
    if (res && res.token) setToken(res.token);
    showResult(els.webauthnResult, res || 'Authenticated');
    toast('Authenticated', 'success');
    switchTab('profile');
  } catch (err) {
    showResult(els.webauthnResult, err.message, true);
    toast('Passkey login failed', 'error');
  } finally {
    els.btnPasskeyLogin.disabled = false;
  }
});

// Init
renderToken();
initTabs();
