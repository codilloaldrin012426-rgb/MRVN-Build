document.addEventListener('DOMContentLoaded', () => {
  const btn = document.getElementById('checkBtn');
  const out = document.getElementById('statusText');
  if (btn && out) {
    btn.addEventListener('click', () => {
      out.textContent = 'WebView JavaScript runtime active.';
    });
  }
});
