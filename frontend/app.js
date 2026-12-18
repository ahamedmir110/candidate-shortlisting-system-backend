const $ = id => document.getElementById(id);
const NEXT = { APPLIED: ['SHORTLISTED', 'Shortlist'], SHORTLISTED: ['REJECTED', 'Reject'] };
let user = null, registering = false;

const csrf = () => (document.cookie.match(/XSRF-TOKEN=([^;]+)/) || [])[1] || '';

async function api(path, method = 'GET', body) {
  if (method !== 'GET' && !csrf()) await fetch('/api/auth/csrf');
  const res = await fetch('/api' + path, {
    method,
    headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': csrf() },
    body: body && JSON.stringify(body)
  });
  const json = await res.json().catch(() => ({}));
  if (!res.ok) {
    if (res.status === 401 && user) show(null);
    throw new Error(Object.values(json.errors || {}).join(', ') || json.message || 'Request failed');
  }
  return json.data;
}

const run = fn => async e => {
  e?.preventDefault();
  $('msg').textContent = '';
  try { await fn(e); } catch (err) { $('msg').textContent = err.message; }
};

function show(u) {
  user = u;
  $('auth').hidden = !!u;
  $('dash').hidden = !u;
  if (!u) { $('rows').replaceChildren(); return; }
  const recruiter = u.role === 'RECRUITER';
  $('who').textContent = `${u.name} (${u.role} dashboard)`;
  $('addForm').hidden = !recruiter;
  $('last').textContent = recruiter ? 'Action' : 'History';
}

async function load() {
  const list = await api('/candidates');
  $('summary').textContent = ['APPLIED', 'SHORTLISTED', 'REJECTED']
    .map(s => `${s}: ${list.filter(c => c.status === s).length}`).join(' | ');
  $('rows').replaceChildren(...list.map(c => {
    const tr = document.createElement('tr');
    for (const v of [c.name, c.email, c.position, c.skills, c.status]) tr.insertCell().textContent = v || '';
    const cell = tr.insertCell();
    if (user.role === 'HR') {
      cell.textContent = c.history.map(h => `${h.status} by ${h.changedBy} (${new Date(h.changedAt).toLocaleDateString()})`).join('; ');
    } else if (NEXT[c.status]) {
      const [status, label] = NEXT[c.status];
      const b = document.createElement('button');
      b.textContent = label;
      b.onclick = run(async () => {
        try { await api(`/candidates/${c.id}/status`, 'PATCH', { status }); }
        finally { await load(); }
      });
      cell.append(b);
    } else cell.textContent = 'Final';
    return tr;
  }));
}

$('toggle').onclick = () => {
  registering = !registering;
  $('name').hidden = !registering;
  $('name').required = registering;
  $('authTitle').textContent = registering ? 'Register (Recruiter)' : 'Login';
  $('toggle').textContent = registering ? 'Back to login' : 'New recruiter? Register';
};

$('authForm').onsubmit = run(async () => {
  const body = { email: $('email').value, password: $('password').value };
  if (registering) await api('/auth/register', 'POST', { name: $('name').value, ...body });
  const data = await api('/auth/login', 'POST', body);
  $('authForm').reset();
  show(data.user);
  await load();
});

$('addForm').onsubmit = run(async () => {
  await api('/candidates', 'POST', Object.fromEntries(new FormData($('addForm'))));
  $('addForm').reset();
  await load();
});

$('logout').onclick = run(async () => { await api('/auth/logout', 'POST'); show(null); });

api('/users/me').then(u => { show(u); return load(); }).catch(() => show(null));
