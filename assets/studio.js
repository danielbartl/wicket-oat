// The hero's studio: a sample app that shows one look after another until the visitor picks
// a skin, a theme or a mode. The pick goes to the whole site (window.__wicketOatLook, set up
// in the page's <head>); from then on the sample app simply follows the page.
(function () {
  var look = window.__wicketOatLook;
  var studio = document.querySelector('.studio');
  if (!look || !studio) return;

  var app = studio.querySelector('.studio-window');
  var status = studio.querySelector('[data-studio-status]');
  var pause = studio.querySelector('[data-studio-pause]');
  var groups = Array.prototype.slice.call(studio.querySelectorAll('[data-look-part]'));
  var reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // A round of looks, ending on the site's own
  var TOUR = [
    { skin: 'lyra', theme: 'console', mode: 'dark' },
    { skin: 'sera', theme: 'paper', mode: 'light' },
    { skin: 'luma', theme: 'harbor', mode: 'dark' },
    { skin: 'sketch', theme: 'default', mode: 'light' },
    { skin: 'siva', theme: 'default', mode: 'light' },
    { skin: 'nova', theme: 'paper', mode: 'dark' },
    { skin: 'rhea', theme: 'console', mode: 'light' },
    { skin: 'mira', theme: 'default', mode: 'dark' },
    look.defaults
  ];
  var INTERVAL = 3200;

  var shown = null;      // the look the sample shows on its own, or null: the page's
  var index = -1;
  var timer = null;
  var paused = false;    // by the Pause button
  var held = false;      // while the pointer or the focus is in the studio
  var visible = true;

  function nameOf(part, value) {
    var button = studio.querySelector('[data-look-part="' + part + '"] [data-look="' + value + '"]');
    if (!button) return value;
    // The button's text without its icon (an aria-hidden emoji or colour dot)
    return Array.prototype.filter.call(button.childNodes, function (node) {
      return node.nodeType !== 1 || !node.hasAttribute('aria-hidden');
    }).map(function (node) { return node.textContent; }).join('').trim();
  }

  function describe(l) {
    return [nameOf('skin', l.skin), nameOf('theme', l.theme), nameOf('mode', l.mode)].join(' · ');
  }

  function current() {
    return shown || look.get();
  }

  function render() {
    var l = current();
    groups.forEach(function (group) {
      var part = group.getAttribute('data-look-part');
      group.querySelectorAll('[data-look]').forEach(function (button) {
        button.setAttribute('aria-pressed', String(button.getAttribute('data-look') === l[part]));
      });
    });
    if (shown) {
      status.textContent = 'Showing ' + describe(l) + '. Pick any to keep it.';
    } else {
      status.textContent = look.picked() ? 'This site now looks like ' + describe(l) + '.' : 'The site\'s own look: ' + describe(l) + '.';
    }
  }

  function show(l) {
    shown = l;
    ['skin', 'theme', 'mode'].forEach(function (part) {
      if (l) app.setAttribute('data-' + part, l[part]);
      else app.removeAttribute('data-' + part);
    });
    render();
  }

  function touring() {
    return !reduced && !look.picked();
  }

  function sync() {
    var run = touring() && !paused && !held && visible;
    if (run && !timer) {
      timer = setInterval(function () {
        index = (index + 1) % TOUR.length;
        show(TOUR[index]);
      }, INTERVAL);
    } else if (!run && timer) {
      clearInterval(timer);
      timer = null;
    }
    pause.hidden = !touring();
    pause.textContent = paused ? 'Play' : 'Pause';
    pause.setAttribute('aria-pressed', String(paused));
  }

  groups.forEach(function (group) {
    var part = group.getAttribute('data-look-part');
    group.addEventListener('click', function (event) {
      var button = event.target.closest('[data-look]');
      if (!button) return;
      var chosen = current();
      chosen[part] = button.getAttribute('data-look');
      look.set(chosen);
      show(null);
      sync();
    });
  });

  pause.addEventListener('click', function () {
    paused = !paused;
    sync();
  });

  studio.addEventListener('pointerenter', function () { held = true; sync(); });
  studio.addEventListener('pointerleave', function () { held = false; sync(); });
  studio.addEventListener('focusin', function () { held = true; sync(); });
  studio.addEventListener('focusout', function (event) {
    if (!studio.contains(event.relatedTarget)) { held = false; sync(); }
  });

  if ('IntersectionObserver' in window) {
    new IntersectionObserver(function (entries) {
      visible = entries[0].isIntersecting;
      sync();
    }).observe(app);
  }

  document.addEventListener('wicket-oat-look', render);
  render();
  sync();
})();
