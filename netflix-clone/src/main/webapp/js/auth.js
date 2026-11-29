// Handles the login and register forms
const form = document.getElementById('auth-form');
const msg = document.getElementById('msg');
const isRegister = form.dataset.mode === 'register';

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  msg.className = 'msg';
  msg.textContent = '';

  try {
    const res = await fetch(isRegister ? 'api/register' : 'api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: new URLSearchParams(new FormData(form))
    });
    const data = await res.json();

    if (!res.ok) {
      msg.className = 'msg error';
      msg.textContent = data.error || 'Something went wrong.';
      return;
    }
    if (isRegister) {
      msg.className = 'msg ok';
      msg.textContent = 'Account created! Redirecting to sign in...';
      setTimeout(() => (window.location.href = 'login.html'), 900);
    } else {
      window.location.href = 'browse.html';
    }
  } catch (err) {
    msg.className = 'msg error';
    msg.textContent = 'Cannot reach the server.';
  }
});
