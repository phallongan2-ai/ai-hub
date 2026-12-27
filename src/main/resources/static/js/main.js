const copyButton = document.querySelector("[data-copy-prompt]");

const videoPlayer = document.querySelector("[data-video-player]");
if (videoPlayer) {
    const playButton = videoPlayer.querySelector("button");
    videoPlayer.hidden = false;
    playButton.addEventListener("click", () => {
        const frame = videoPlayer.querySelector("template").content.querySelector("iframe").cloneNode(true);
        const playerUrl = new URL(frame.getAttribute("src"));
        playerUrl.searchParams.set("autoplay", "1");
        frame.src = playerUrl.href;
        videoPlayer.replaceChildren(frame);
        frame.focus();
    });
}

function copyWithSelection(promptElement) {
    const selection = window.getSelection();
    const range = document.createRange();
    range.selectNodeContents(promptElement);
    promptElement.focus();
    selection.removeAllRanges();
    selection.addRange(range);
    if (document.execCommand && document.execCommand("copy")) {
        selection.removeAllRanges();
        return true;
    }
    return false;
}

if (copyButton) {
    copyButton.addEventListener("click", async () => {
        const promptElement = document.getElementById("prompt-text");
        const status = document.querySelector(".copy-status");
        let copied = false;
        if (navigator.clipboard?.writeText) {
            try {
                await navigator.clipboard.writeText(promptElement.textContent);
                copied = true;
            } catch {
                // Some browsers require the selection-based copy method.
            }
        }
        if (!copied) {
            try {
                copied = copyWithSelection(promptElement);
            } catch {
                promptElement.focus();
            }
        }
        status.textContent = copied ? "Prompt copied." : "Select the text and use your device’s Copy command.";
    });
}

document.querySelectorAll("form").forEach(form => {
    form.addEventListener("submit", event => {
        if (form.hasAttribute("data-confirm-delete") &&
            !window.confirm("Delete “" + form.dataset.recordName + "”? This item will be removed from the library.")) {
            event.preventDefault();
            return;
        }
        form.setAttribute("aria-busy", "true");
    });
});
window.addEventListener("pageshow", () => {
    document.querySelectorAll('form[aria-busy="true"]').forEach(form => form.removeAttribute("aria-busy"));
});

document.querySelectorAll("[data-toggle-password]").forEach(button => {
    button.addEventListener("click", () => {
        const input = document.getElementById(button.dataset.togglePassword);
        if (!input) return;
        const hidden = input.type === "password";
        input.type = hidden ? "text" : "password";
        button.textContent = hidden ? "Hide password" : "Show password";
        button.setAttribute("aria-label", hidden ? "Hide password" : "Show password");
        button.setAttribute("aria-pressed", hidden ? "true" : "false");
    });
});

const strengthInput = document.querySelector("[data-password-strength]");
if (strengthInput) {
    const bar = document.querySelector("[data-strength-bar]");
    const hint = document.querySelector("[data-strength-text]");
    const updateStrength = () => {
        const value = strengthInput.value || "";
        const checks = [
            value.length >= 8 && new TextEncoder().encode(value).length <= 72,
            /[A-Z]/.test(value),
            /[a-z]/.test(value),
            /[0-9]/.test(value),
            /[^A-Za-z0-9\x09-\x0d\x20]/.test(value)
        ];
        const score = checks.filter(Boolean).length;
        bar.classList.remove("strength-weak", "strength-medium", "strength-strong");
        if (!value) {
            hint.textContent = "Use at least 8 characters and at most 72 UTF-8 bytes. Include A–Z, a–z, 0–9, and a character outside those ranges other than a space, tab, or line break.";
            return;
        }
        if (score <= 2) {
            bar.classList.add("strength-weak");
            hint.textContent = "Strength: Weak. Include uppercase and lowercase letters, a digit, and a special character.";
        } else if (score <= 4) {
            bar.classList.add("strength-medium");
            hint.textContent = "Strength: Fair. Check the length and required character types.";
        } else {
            bar.classList.add("strength-strong");
            hint.textContent = "Strength: Strong. All password requirements are met.";
        }
    };
    strengthInput.addEventListener("input", updateStrength);
    updateStrength();
}

async function copyPlainText(text) {
    if (!text) return false;
    if (navigator.clipboard?.writeText) {
        try {
            await navigator.clipboard.writeText(text);
            return true;
        } catch {
            // Fall back to textarea selection copy when Clipboard API is restricted.
        }
    }
    const helper = document.createElement("textarea");
    helper.value = text;
    helper.setAttribute("readonly", "");
    helper.style.position = "fixed";
    helper.style.top = "-1000px";
    helper.style.opacity = "0";
    document.body.appendChild(helper);
    helper.select();
    let copied = false;
    try {
        copied = Boolean(document.execCommand && document.execCommand("copy"));
    } catch {
        copied = false;
    } finally {
        document.body.removeChild(helper);
    }
    return copied;
}

const qrModal = document.getElementById("telegram-qr-modal");
if (qrModal) {
    let lastFocused = null;
    const copyStatus = qrModal.querySelector(".qr-copy-status");
    const closeTargets = qrModal.querySelectorAll("[data-close-qr-modal]");
    const copyUsernameButton = qrModal.querySelector("[data-copy-username]");

    const openQrModal = trigger => {
        lastFocused = trigger || document.activeElement;
        if (copyStatus) {
            copyStatus.textContent = "";
        }
        qrModal.hidden = false;
        document.body.classList.add("shop-modal-open");
        const firstFocusTarget = qrModal.querySelector(".shop-modal-x") || qrModal.querySelector(".btn-telegram");
        if (firstFocusTarget) {
            firstFocusTarget.focus();
        }
    };

    const closeQrModal = () => {
        if (qrModal.hidden) return;
        qrModal.hidden = true;
        document.body.classList.remove("shop-modal-open");
        if (lastFocused && typeof lastFocused.focus === "function") {
            lastFocused.focus();
        }
        lastFocused = null;
    };

    document.querySelectorAll("[data-open-qr-modal]").forEach(trigger => {
        trigger.addEventListener("click", () => openQrModal(trigger));
    });

    closeTargets.forEach(target => {
        target.addEventListener("click", closeQrModal);
    });

    document.addEventListener("keydown", event => {
        if (qrModal.hidden) return;
        if (event.key === "Escape") {
            closeQrModal();
            return;
        }
        if (event.key === "Tab") {
            const focusable = Array.from(qrModal.querySelectorAll(
                'a[href], button:not([disabled]), input:not([disabled]), [tabindex]:not([tabindex="-1"])'
            )).filter(el => el.offsetParent !== null);
            if (focusable.length === 0) return;
            const first = focusable[0];
            const last = focusable[focusable.length - 1];
            if (event.shiftKey && document.activeElement === first) {
                event.preventDefault();
                last.focus();
            } else if (!event.shiftKey && document.activeElement === last) {
                event.preventDefault();
                first.focus();
            }
        }
    });

    if (copyUsernameButton && copyStatus) {
        copyUsernameButton.addEventListener("click", async () => {
            const username = copyUsernameButton.dataset.copyValue || "@AITOOLIFY_BOT";
            const copied = await copyPlainText(username);
            copyStatus.textContent = copied
                ? `Copied ${username} to clipboard.`
                : `Copy this username manually: ${username}`;
        });
    }
}

document.querySelectorAll("[data-auto-submit]").forEach(select => {
    select.addEventListener("change", () => {
        if (select.form) {
            select.form.submit();
        }
    });
});

document.querySelectorAll("[data-bookmark-form]").forEach(form => {
    form.addEventListener("submit", async event => {
        if (!window.fetch || !window.FormData) return;
        event.preventDefault();
        const button = form.querySelector(".bookmark-btn");
        if (!button || button.disabled) return;
        button.disabled = true;
        try {
            const response = await fetch(form.action, {
                method: "POST",
                body: new FormData(form),
                headers: {
                    "X-Requested-With": "XMLHttpRequest",
                    "Accept": "application/json"
                },
                credentials: "same-origin"
            });
            if (!response.ok || response.redirected) {
                form.submit();
                return;
            }
            const data = await response.json();
            const saved = Boolean(data.saved);
            const title = form.dataset.tutorialTitle || "tutorial";
            button.classList.toggle("is-saved", saved);
            button.setAttribute("aria-pressed", saved ? "true" : "false");
            button.setAttribute(
                "aria-label",
                saved ? `Remove ${title} from favorites` : `Save ${title} to favorites`
            );
            button.setAttribute(
                "title",
                saved ? "Saved in My Favorites — click to remove" : "Save to My Favorites"
            );
            const label = button.querySelector("[data-bookmark-label]");
            if (label) {
                label.textContent = saved ? "Saved" : "Save to Favorites";
            }

            const countBadge = document.querySelector("[data-nav-fav-count]");
            if (countBadge && typeof data.count === "number") {
                countBadge.textContent = String(data.count);
                countBadge.hidden = data.count === 0;
            }

            const favPage = document.querySelector("[data-favorites-page]");
            if (favPage && !saved) {
                const card = form.closest("[data-favorite-card]");
                if (card) card.remove();
                const countText = favPage.querySelector("[data-favorites-count]");
                const grid = favPage.querySelector("[data-favorites-grid]");
                const empty = favPage.querySelector("[data-favorites-empty]");
                const remaining = typeof data.count === "number"
                    ? data.count
                    : favPage.querySelectorAll("[data-favorite-card]").length;
                if (countText) countText.textContent = `Saved tutorials: ${remaining}`;
                if (remaining === 0) {
                    if (grid) grid.hidden = true;
                    if (empty) empty.hidden = false;
                }
            }
        } catch {
            form.submit();
        } finally {
            button.disabled = false;
            form.removeAttribute("aria-busy");
        }
    });
});

document.querySelectorAll("[data-copy-btn]").forEach(button => {
    button.addEventListener("click", async () => {
        const targetId = button.dataset.copyTarget;
        const source = targetId ? document.getElementById(targetId) : null;
        if (!source) return;
        const status = document.querySelector(`[data-copy-status-for="${targetId}"]`);
        const copied = await copyPlainText(source.textContent);
        const label = button.dataset.copyLabel || "Copied.";
        if (status) {
            status.textContent = copied ? label : "Select the text and use your device’s Copy command.";
        }
    });
});

const copyLyricsButton = document.querySelector("[data-copy-lyrics]");
if (copyLyricsButton) {
    copyLyricsButton.addEventListener("click", async () => {
        const targetId = copyLyricsButton.dataset.copyTarget || "lyrics-copy-source";
        const source = document.getElementById(targetId);
        const status = document.querySelector("[data-lyrics-status]");
        if (!source) return;
        const copied = await copyPlainText(source.textContent);
        if (status) {
            status.textContent = copied
                ? "Chinese lyrics, Pinyin, and English translation copied."
                : "Select the lyrics text and copy manually.";
        }
    });
}

document.querySelectorAll("[data-checklist-container]").forEach(container => {
    const tutorialId = container.dataset.tutorialId || "tutorial";
    const storageKey = `aihub:tutorial-checklist:${tutorialId}`;
    const checkboxes = Array.from(container.querySelectorAll("[data-checklist-item]"));
    const countLabel = container.querySelector("[data-checklist-count]");
    const progressBar = container.querySelector("[data-checklist-bar]");
    const resetButton = container.querySelector("[data-checklist-reset]");

    function readState() {
        try {
            const raw = window.localStorage.getItem(storageKey);
            const parsed = raw ? JSON.parse(raw) : {};
            return parsed && typeof parsed === "object" ? parsed : {};
        } catch {
            return {};
        }
    }

    function writeState(state) {
        try {
            window.localStorage.setItem(storageKey, JSON.stringify(state));
        } catch {
            // Ignore quota or storage restriction errors cleanly.
        }
    }

    function refreshProgress() {
        const total = checkboxes.length;
        const completed = checkboxes.filter(cb => cb.checked).length;
        if (countLabel) {
            countLabel.textContent = `${completed} of ${total} completed`;
        }
        if (progressBar) {
            const pct = total === 0 ? 0 : Math.round((completed / total) * 100);
            progressBar.style.width = `${pct}%`;
        }
        checkboxes.forEach(cb => {
            const row = cb.closest(".checklist-item-label");
            if (row) row.classList.toggle("is-checked", cb.checked);
        });
    }

    const initialState = readState();
    checkboxes.forEach(cb => {
        const key = cb.dataset.stepKey;
        if (key && initialState[key] === true) {
            cb.checked = true;
        }
        cb.addEventListener("change", () => {
            const nextState = readState();
            if (key) {
                if (cb.checked) {
                    nextState[key] = true;
                } else {
                    delete nextState[key];
                }
                writeState(nextState);
            }
            refreshProgress();
        });
    });

    if (resetButton) {
        resetButton.addEventListener("click", () => {
            checkboxes.forEach(cb => {
                cb.checked = false;
            });
            try {
                window.localStorage.removeItem(storageKey);
            } catch {
                // Ignore storage restriction.
            }
            refreshProgress();
        });
    }

    refreshProgress();
});

document.querySelectorAll("[data-chapter-seek]").forEach(btn => {
    btn.addEventListener("click", () => {
        const video = document.querySelector("video.local-video-player");
        const seconds = Number(btn.dataset.seekSeconds || 0);
        if (!video || Number.isNaN(seconds)) return;
        video.currentTime = seconds;
        video.play().catch(() => {});
        video.scrollIntoView({ behavior: "smooth", block: "center" });
    });
});
