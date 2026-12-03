const form = document.querySelector('.search');
const submit = form.querySelector('button');
const initialLabel = submit.innerHTML;
form.addEventListener('submit', () => {
  submit.disabled = true;
  submit.textContent = '查询中…';
});
window.addEventListener('pageshow', () => {
  submit.disabled = false;
  submit.innerHTML = initialLabel;
});
