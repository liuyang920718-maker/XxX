document.querySelectorAll('.auth-form').forEach(form => form.addEventListener('submit', () => {
  const button = form.querySelector('[type=submit]');
  button.disabled = true;
  button.textContent = button.dataset.pending;
}));
const toggle = document.getElementById('toggle-password');
if (toggle) toggle.addEventListener('click', () => {
  const visible = toggle.getAttribute('aria-pressed') !== 'true';
  document.querySelectorAll('#password, #confirm').forEach(input => input.type = visible ? 'text' : 'password');
  toggle.setAttribute('aria-pressed', String(visible));
  toggle.textContent = visible ? '隐藏密码' : '显示密码';
});
window.addEventListener('pageshow', () => document.querySelectorAll('.auth-form [type=submit]').forEach(button => {
  button.disabled = false;
  button.textContent = button.dataset.pending === '登录中…' ? '登录' : '创建账号';
}));
