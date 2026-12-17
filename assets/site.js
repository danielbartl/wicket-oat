// What every page of the site shares: the menu on narrow screens and the light/dark button.
// The look itself (skin, theme and mode on <html>) is applied in each page's <head>.
(function () {
  var root = document.documentElement;
  var look = window.__wicketOatLook;
  var navToggle = document.getElementById('nav-toggle');
  var navLinks = document.getElementById('site-nav-links');
  var modeToggle = document.getElementById('mode-toggle');

  if (navToggle && navLinks) {
    navToggle.addEventListener('click', function () {
      var isOpen = !navLinks.hidden;
      navLinks.hidden = isOpen;
      navToggle.setAttribute('aria-expanded', String(!isOpen));
    });
    navLinks.querySelectorAll('a').forEach(function (link) {
      link.addEventListener('click', function () {
        navLinks.hidden = true;
        navToggle.setAttribute('aria-expanded', 'false');
      });
    });
  }

  var systemDark = window.matchMedia('(prefers-color-scheme: dark)');

  function isDark() {
    var mode = root.getAttribute('data-mode');
    return mode === 'dark' || (mode !== 'light' && systemDark.matches);
  }

  function updateModeToggle() {
    if (!modeToggle) return;
    var dark = isDark();
    var label = dark ? 'Switch to light mode' : 'Switch to dark mode';
    modeToggle.textContent = dark ? '☀️' : '🌙';
    modeToggle.setAttribute('aria-label', label);
    modeToggle.setAttribute('title', label);
  }

  if (modeToggle && look) {
    modeToggle.addEventListener('click', function () {
      look.set({ mode: isDark() ? 'light' : 'dark' });
    });
  }
  document.addEventListener('wicket-oat-look', updateModeToggle);
  if (systemDark.addEventListener) systemDark.addEventListener('change', updateModeToggle);
  updateModeToggle();
})();
