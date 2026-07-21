/**
 * UTN GolMundial 2026 - Tema Adaptativo (Adaptive Theme)
 *
 * Detecta la preferencia del sistema operativo (prefers-color-scheme),
 * permite conmutación manual con el botón de la barra de navegación y
 * persiste la elección en localStorage para futuras visitas.
 *
 * También controla el menú hamburguesa en modo responsive.
 */
(function () {
    'use strict';

    var STORAGE_KEY = 'gm-theme';

    // ---------- THEME ----------
    function getPreferredTheme() {
        var stored = localStorage.getItem(STORAGE_KEY);
        if (stored) return stored;
        return window.matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark';
    }

    function applyTheme(theme) {
        document.documentElement.setAttribute('data-theme', theme);
        // Update toggle icon
        var btn = document.getElementById('gm-theme-btn');
        if (btn) {
            btn.textContent = theme === 'dark' ? '☀️' : '🌙';
            btn.setAttribute('title', theme === 'dark' ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro');
        }
    }

    function toggleTheme() {
        var current = document.documentElement.getAttribute('data-theme') || getPreferredTheme();
        var next = current === 'dark' ? 'light' : 'dark';
        localStorage.setItem(STORAGE_KEY, next);
        applyTheme(next);
    }

    // Apply on load
    applyTheme(getPreferredTheme());

    // Listen for OS theme change
    window.matchMedia('(prefers-color-scheme: light)').addEventListener('change', function (e) {
        if (!localStorage.getItem(STORAGE_KEY)) {
            applyTheme(e.matches ? 'light' : 'dark');
        }
    });

    // Expose toggle globally for the onclick
    window.gmToggleTheme = toggleTheme;

    // ---------- HAMBURGER MENU ----------
    window.gmToggleNav = function () {
        var nav = document.querySelector('.gm-nav');
        if (nav) nav.classList.toggle('gm-nav-open');
    };

})();
