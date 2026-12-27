(() => {
    const storageKey = "aihub-theme";
    const root = document.documentElement;
    const systemTheme = window.matchMedia?.("(prefers-color-scheme: dark)");
    let preference = "system";
    let storage;
    let control;

    function restorePreference() {
        try {
            const saved = storage.getItem(storageKey);
            preference = saved === "light" || saved === "dark" ? saved : "system";
        } catch {
            storage = null;
        }
    }

    function applyTheme() {
        const effective = preference === "system" ? (systemTheme?.matches ? "dark" : "light") : preference;
        root.dataset.bsTheme = effective;
        root.dataset.themePreference = preference;
        if (control) {
            control.value = preference;
            const mode = effective === "dark" ? "dark" : "light";
            const source = preference === "system" ? " using system settings" : "";
            control.title = "Choose theme (currently " + mode + source + ")";
            if (control.labels && control.labels[0]) {
                control.labels[0].title = control.title;
            }
        }
    }

    // Run before stylesheets so the first paint already uses the chosen scheme.
    try {
        storage = window.localStorage;
    } catch {
        storage = null;
    }
    if (storage) restorePreference();
    applyTheme();

    document.addEventListener("DOMContentLoaded", () => {
        requestAnimationFrame(() => requestAnimationFrame(() => root.classList.add("theme-ready")));
        control = document.getElementById("theme-preference");
        if (!control) return;
        applyTheme();
        control.addEventListener("change", () => {
            preference = control.value;
            applyTheme();
            if (storage) {
                try {
                    storage.setItem(storageKey, preference);
                } catch {
                    // Keep the current tab working when a browser blocks writes.
                    storage = null;
                }
            }
        });
    }, { once: true });

    function syncSystemTheme() {
        if (preference === "system") applyTheme();
    }
    if (systemTheme?.addEventListener) systemTheme.addEventListener("change", syncSystemTheme);
    else systemTheme?.addListener(syncSystemTheme);

    window.addEventListener("storage", event => {
        if (storage && event.storageArea === storage && (event.key === storageKey || event.key === null)) {
            restorePreference();
            applyTheme();
        }
    });
    window.addEventListener("pageshow", event => {
        if (event.persisted) {
            if (storage) restorePreference();
            applyTheme();
        }
    });
})();
