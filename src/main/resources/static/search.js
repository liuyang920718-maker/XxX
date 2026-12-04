const form = document.querySelector('.search');
if (form) {
  const submit = form.querySelector('[type=submit]');
  const label = submit.innerHTML;
  form.addEventListener('submit', () => { submit.disabled = true; submit.textContent = '查询中…'; });
  form.addEventListener('reset', event => { event.preventDefault(); form.querySelector('input').value = ''; form.querySelector('input').focus(); });
  window.addEventListener('pageshow', () => { submit.disabled = false; submit.innerHTML = label; });
}
