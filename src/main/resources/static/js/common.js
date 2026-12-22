(() => {
  const THEME_KEY = "blog_theme_v1";
  const THEMES = [
    { id: "theme-current", label: "标准" },
    { id: "theme-handdrawn", label: "深色" },
    { id: "theme-neobrutal", label: "绘本" }
  ];
  const SHAKE_MS = 220;
  const DROP_MS = 280;
  const FADE_MS = 340;

  function isValidTheme(themeId) {
    return THEMES.some((theme) => theme.id === themeId);
  }

  function getStoredTheme() {
    try {
      const stored = window.localStorage.getItem(THEME_KEY);
      return isValidTheme(stored) ? stored : "theme-current";
    } catch (_) {
      return "theme-current";
    }
  }

  function persistTheme(themeId) {
    try {
      window.localStorage.setItem(THEME_KEY, themeId);
    } catch (_) {
      // Ignore storage failures, runtime should still work with default theme.
    }
  }

  function getThemeById(themeId) {
    return THEMES.find((theme) => theme.id === themeId) || THEMES[0];
  }

  function getNextThemeId(themeId) {
    const index = THEMES.findIndex((theme) => theme.id === themeId);
    const currentIndex = index >= 0 ? index : 0;
    return THEMES[(currentIndex + 1) % THEMES.length].id;
  }

  function updateThemeFiles(switcher, currentThemeId) {
    if (!switcher) return;

    const files = Array.from(switcher.querySelectorAll("[data-theme-file]"));
    if (!files.length) return;

    const currentIndex = THEMES.findIndex((theme) => theme.id === currentThemeId);
    const safeIndex = currentIndex >= 0 ? currentIndex : 0;
    const queue = [
      THEMES[(safeIndex + 1) % THEMES.length].id,
      THEMES[(safeIndex + 2) % THEMES.length].id,
      THEMES[safeIndex].id
    ];

    files.forEach((file) => {
      const themeId = file.getAttribute("data-theme-file");
      const stackIndex = queue.indexOf(themeId);
      file.setAttribute("data-stack", stackIndex >= 0 ? String(stackIndex) : "2");
      file.classList.toggle("is-active", themeId === currentThemeId);
    });
  }

  function updateThemeLabel(switcher, currentThemeId) {
    if (!switcher) return;
    const labelEl = switcher.querySelector("[data-theme-label]");
    if (!labelEl) return;
    const theme = getThemeById(currentThemeId);
    labelEl.textContent = theme.label;
  }

  function applyTheme(themeId, options) {
    const { animate = false, persist = false, switcher = null } = options || {};
    const root = document.documentElement;
    const nextThemeId = isValidTheme(themeId) ? themeId : "theme-current";

    if (animate) {
      root.classList.add("theme-fading");
      window.setTimeout(() => {
        root.classList.remove("theme-fading");
      }, FADE_MS);
    }

    root.setAttribute("data-theme", nextThemeId);

    if (persist) {
      persistTheme(nextThemeId);
    }

    updateThemeFiles(switcher, nextThemeId);
    updateThemeLabel(switcher, nextThemeId);
    return nextThemeId;
  }

  function initThemeSwitcher() {
    const switcher = document.querySelector("[data-theme-switcher]");
    let currentThemeId = applyTheme(getStoredTheme(), { animate: false, persist: false, switcher });

    if (!switcher) {
      return;
    }

    let isAnimating = false;

    switcher.addEventListener("click", () => {
      if (isAnimating) {
        return;
      }

      isAnimating = true;
      const nextThemeId = getNextThemeId(currentThemeId);
      const droppingFile = switcher.querySelector(`[data-theme-file="${nextThemeId}"]`);

      switcher.classList.add("is-shaking");

      window.setTimeout(() => {
        switcher.classList.remove("is-shaking");

        if (droppingFile) {
          droppingFile.classList.add("is-dropping");
        }

        window.setTimeout(() => {
          if (droppingFile) {
            droppingFile.classList.remove("is-dropping");
          }

          currentThemeId = applyTheme(nextThemeId, {
            animate: true,
            persist: true,
            switcher
          });
          isAnimating = false;
        }, DROP_MS);
      }, SHAKE_MS);
    });
  }

  function initMobileMenu() {
    const menuBtn = document.getElementById("menuBtn");
    const mobileNav = document.getElementById("mobileNav");
    if (!menuBtn || !mobileNav) return;

    menuBtn.addEventListener("click", () => {
      mobileNav.classList.toggle("open");
      menuBtn.classList.toggle("active");
    });
  }

  function initHeaderScrollState() {
    const header = document.querySelector(".site-header");
    if (!header) return;

    const updateHeaderState = () => {
      header.classList.toggle("scrolled", window.scrollY > 10);
    };

    window.addEventListener("scroll", updateHeaderState);
    updateHeaderState();
  }

  function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach((anchor) => {
      anchor.addEventListener("click", (event) => {
        const href = anchor.getAttribute("href");
        if (!href || href.length < 2) return;

        const target = document.querySelector(href);
        if (!target) return;

        event.preventDefault();
        target.scrollIntoView({ behavior: "smooth" });
      });
    });
  }

  function initButtonPressEffect() {
    document.querySelectorAll(".btn").forEach((button) => {
      button.addEventListener("click", function () {
        this.style.transform = "translate(2px, 2px)";
        this.style.boxShadow = "none";

        window.setTimeout(() => {
          this.style.transform = "";
          this.style.boxShadow = "";
        }, 120);
      });
    });
  }

  function run() {
    initThemeSwitcher();
    initMobileMenu();
    initHeaderScrollState();
    initSmoothScroll();
    initButtonPressEffect();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", run);
  } else {
    run();
  }
})();
