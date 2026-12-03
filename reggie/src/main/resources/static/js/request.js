// Unified request wrapper: token attach, business code handling, 401 redirect
const TOKEN_KEY_ADMIN = 'admin_token';
const TOKEN_KEY_USER = 'user_token';

function getToken(side) {
  return localStorage.getItem(side === 'user' ? TOKEN_KEY_USER : TOKEN_KEY_ADMIN);
}
function setToken(side, t) {
  localStorage.setItem(side === 'user' ? TOKEN_KEY_USER : TOKEN_KEY_ADMIN, t);
}
function clearToken(side) {
  localStorage.removeItem(side === 'user' ? TOKEN_KEY_USER : TOKEN_KEY_ADMIN);
  localStorage.removeItem(side === 'user' ? 'user_info' : 'admin_info');
}

async function request(url, { method = 'GET', body, side = 'admin' } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken(side);
  if (token) headers['token'] = token;
  const opt = { method, headers };
  if (body !== undefined) opt.body = JSON.stringify(body);

  let resp;
  try {
    resp = await fetch(url, opt);
  } catch (e) {
    toast('Network error, backend may not be running', 'err');
    throw e;
  }
  const res = await resp.json();

  if (res.code === 1) return res;

  if (res.code === 401) {
    toast('Login expired, please re-login', 'err');
    const isUser = location.pathname.indexOf('/views/user/') >= 0;
    clearToken(isUser ? 'user' : 'admin');
    setTimeout(() => location.replace(isUser ? '/views/user/login.html' : '/views/admin/login.html'), 800);
    throw new Error(res.msg);
  }

  toast(res.msg || 'Operation failed', 'err');
  throw new Error(res.msg || 'Operation failed');
}

function toast(msg, type = 'info') {
  let box = document.getElementById('toast');
  if (!box) {
    box = document.createElement('div');
    box.id = 'toast';
    document.body.appendChild(box);
  }
  const item = document.createElement('div');
  item.className = 'toast-item ' + type;
  item.textContent = msg;
  box.appendChild(item);
  setTimeout(() => {
    item.style.opacity = '0';
    item.style.transform = 'translateY(-12px)';
    setTimeout(() => item.remove(), 300);
  }, 2600);
}