document.addEventListener('DOMContentLoaded', () => {
  const btn = document.getElementById('pingBtn');
  const out = document.getElementById('pingOut');
  if (btn && out) {
    let taps = 0;
    btn.addEventListener('click', () => {
      taps += 1;
      out.textContent = 'JavaScript active (' + taps + ')';
    });
  }
});
