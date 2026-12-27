// Comprehensive read-only Playwright E2E, security header, accessibility, and responsive QA suite.
// Usage:
//   $env:BASE_URL = 'http://127.0.0.1:8080'   # optional, defaults to http://127.0.0.1:8080
//   node scripts/check-e2e-quality.cjs
const { chromium } = require('playwright');

const BASE_URL = process.env.BASE_URL || 'http://127.0.0.1:8080';

async function checkPage(context, path, opts = {}) {
    const page = await context.newPage();
    if (opts.viewport) await page.setViewportSize(opts.viewport);
    const consoleErrors = [];
    const pageErrors = [];
    const badResponses = [];

    page.on('console', msg => {
        if (msg.type() === 'error') consoleErrors.push(msg.text());
    });
    page.on('pageerror', err => pageErrors.push(String(err)));
    page.on('response', res => {
        const status = res.status();
        if (status >= 400 && !opts.allowStatus?.includes(status)) {
            badResponses.push(`${status} ${res.url()}`);
        }
    });

    const resp = await page.goto(BASE_URL + path, { waitUntil: 'networkidle', timeout: 25000 });
    const status = resp ? resp.status() : 0;
    const headers = resp ? resp.headers() : {};

    await page.evaluate(async () => {
        window.scrollTo(0, document.body.scrollHeight);
        await new Promise(r => setTimeout(r, 350));
        window.scrollTo(0, 0);
        await new Promise(r => setTimeout(r, 150));
    });

    const metrics = await page.evaluate(() => {
        const imgs = Array.from(document.querySelectorAll('img')).filter(img => {
            const style = window.getComputedStyle(img);
            return style.display !== 'none' && style.visibility !== 'hidden' && img.offsetParent !== null;
        });
        const brokenImgs = imgs.filter(img => !img.complete || img.naturalWidth === 0).map(i => i.getAttribute('src'));
        const overflow = document.documentElement.scrollWidth > window.innerWidth + 1;
        const text = document.body.innerText || '';
        const hasVnd = /\bVND\b|\bVNĐ\b|₫/i.test(text);
        return {
            title: document.title,
            visibleImages: imgs.length,
            brokenImgs,
            overflow,
            scrollWidth: document.documentElement.scrollWidth,
            innerWidth: window.innerWidth,
            hasVnd
        };
    });

    return { page, status, headers, consoleErrors, pageErrors, badResponses, metrics };
}

(async () => {
    const browser = await chromium.launch({ channel: 'chrome', headless: true });
    const results = [];
    const failures = [];

    function record(name, ok, detail) {
        results.push({ name, ok, detail });
        if (!ok) failures.push(`${name}: ${detail}`);
        console.log(`${ok ? 'PASS' : 'FAIL'} | ${name} | ${detail}`);
    }

    try {
        const context = await browser.newContext({ viewport: { width: 1440, height: 900 } });

        // 1. Homepage, security headers, WCAG semantics, Dark Mode toggle
        {
            const r = await checkPage(context, '/');
            const bodyText = await r.page.innerText('body');
            const lowerBody = bodyText.toLowerCase();
            const hasPinned1 = lowerBody.includes('pinned #01');
            const hasPinned2 = lowerBody.includes('pinned #02');
            const hasUsd = bodyText.includes('$');
            record('Homepage desktop light',
                r.status === 200 && r.consoleErrors.length === 0 && r.pageErrors.length === 0
                && r.badResponses.length === 0 && r.metrics.brokenImgs.length === 0
                && !r.metrics.overflow && !r.metrics.hasVnd && hasPinned1 && hasPinned2 && hasUsd,
                `HTTP ${r.status}, imgs=${r.metrics.visibleImages}, broken=${r.metrics.brokenImgs.length}`);

            const pp = r.headers['permissions-policy'] || '';
            const coop = r.headers['cross-origin-opener-policy'] || '';
            const xfo = r.headers['x-frame-options'] || '';
            record('HTTP security headers (Permissions-Policy + COOP + XFO)',
                pp.includes('camera=()') && coop === 'same-origin' && xfo === 'SAMEORIGIN',
                `PP="${pp}", COOP="${coop}", XFO="${xfo}"`);

            const a11yChecks = await r.page.evaluate(() => {
                const activeNav = document.querySelector('.site-nav a.active');
                const selectedPill = document.querySelector('.pills a.selected');
                const badArrowLinks = Array.from(document.querySelectorAll('a.card-arrow-link'))
                    .filter(a => a.getAttribute('aria-hidden') === 'true' && a.getAttribute('tabindex') !== '-1').length;
                const timeCount = document.querySelectorAll('.card-date time').length;
                return {
                    navAriaCurrent: activeNav ? activeNav.getAttribute('aria-current') : null,
                    pillAriaCurrent: selectedPill ? selectedPill.getAttribute('aria-current') : null,
                    badArrowLinks,
                    timeCount
                };
            });
            record('WCAG aria-current, card-arrow tabindex=-1, semantic <time>',
                a11yChecks.navAriaCurrent === 'page' && a11yChecks.pillAriaCurrent === 'true'
                && a11yChecks.badArrowLinks === 0 && a11yChecks.timeCount >= 2,
                JSON.stringify(a11yChecks));

            await r.page.selectOption('#theme-preference', 'dark');
            await r.page.waitForTimeout(150);
            const themeAttr = await r.page.getAttribute('html', 'data-bs-theme');
            record('Theme switch to Dark Mode', themeAttr === 'dark', `data-bs-theme=${themeAttr}`);
            await r.page.selectOption('#theme-preference', 'light');
            await r.page.close();
        }

        // 2. Malformed URL 400 error handling
        {
            const r = await checkPage(context, '/tutorials/not-a-number', { allowStatus: [400] });
            const text = await r.page.innerText('body');
            record('GlobalExceptionHandler friendly HTTP 400 page',
                r.status === 400 && text.includes('Invalid request') && text.includes('Browse tutorials') && r.pageErrors.length === 0,
                `HTTP ${r.status}`);
            await r.page.close();
        }

        // 3. Tutorials library filters, sorting, pagination, empty state
        {
            const r1 = await checkPage(context, '/tutorials');
            const links = await r1.page.$$eval('a[href^="/tutorials/"]', els => [...new Set(els.map(e => e.getAttribute('href')))]);
            const timeCount = await r1.page.locator('.card-date time').count();
            record('Tutorials library page 1 + <time> tags',
                r1.status === 200 && r1.badResponses.length === 0 && r1.metrics.brokenImgs.length === 0 && links.length >= 3 && timeCount >= 3,
                `HTTP ${r1.status}, links=${links.length}, timeTags=${timeCount}`);
            await r1.page.close();

            const r2 = await checkPage(context, '/tutorials?search=SUNO&category=Music+AI&sort=title-asc');
            const text2 = await r2.page.innerText('body');
            record('Tutorials case-insensitive search + category + sort',
                r2.status === 200 && text2.toLowerCase().includes('suno') && text2.includes('Clear Filters'),
                `HTTP ${r2.status}`);
            await r2.page.close();

            const r3 = await checkPage(context, '/tutorials?page=2');
            record('Tutorials pagination page 2', r3.status === 200 && r3.badResponses.length === 0, `HTTP ${r3.status}`);
            await r3.page.close();

            const r4 = await checkPage(context, '/tutorials?search=zzznomatch999');
            const text4 = await r4.page.innerText('body');
            record('Tutorials empty search state', r4.status === 200 && text4.toLowerCase().includes('no matching tutorials'), `HTTP ${r4.status}`);
            await r4.page.close();
        }

        // 4. Tutorial detail pages (local video or clean-clone fallback, rich guide, YouTube embed)
        {
            const rHome = await checkPage(context, '/tutorials?sort=newest');
            const p1 = await rHome.page.$$eval('a[href^="/tutorials/"]', els =>
                [...new Set(els.map(e => e.getAttribute('href')).filter(h => /^\/tutorials\/\d+$/.test(h)))]);
            await rHome.page.close();
            const rP2 = await checkPage(context, '/tutorials?page=2');
            const p2 = await rP2.page.$$eval('a[href^="/tutorials/"]', els =>
                [...new Set(els.map(e => e.getAttribute('href')).filter(h => /^\/tutorials\/\d+$/.test(h)))]);
            await rP2.page.close();

            let localMediaChecked = 0, richGuide = false, ytEmbed = false;
            for (const link of [...new Set([...p1, ...p2])]) {
                const r = await checkPage(context, link);
                const html = await r.page.content();
                const hasFallback = html.includes('Local demo video file not bundled in Git');
                const hasLocalVideo = html.includes('class="local-video-player"');
                if (hasFallback || hasLocalVideo) {
                    localMediaChecked++;
                    record(`Local video or clean-clone fallback (${link})`,
                        r.status === 200 && r.badResponses.length === 0 && r.consoleErrors.length === 0,
                        `mode=${hasLocalVideo ? 'video' : 'fallback'}, badRes=${r.badResponses.length}`);
                }
                if (html.includes('/audio/yue_xia_xiang_si.mp3')) {
                    richGuide = true;
                    const audioRes = await r.page.request.get(BASE_URL + '/audio/yue_xia_xiang_si.mp3');
                    await r.page.click('[data-copy-prompt]');
                    await r.page.waitForTimeout(100);
                    const copyMsg = await r.page.innerText('.copy-status');
                    record(`Tutorial #02 rich guide + audio (${link})`,
                        audioRes.status() === 200 && html.includes('月下相思') && copyMsg.length > 0 && r.badResponses.length === 0,
                        `audioHTTP=${audioRes.status()}, copy="${copyMsg.trim()}"`);
                }
                if ((await r.page.locator('[data-video-player]').count()) > 0 && !ytEmbed) {
                    ytEmbed = true;
                    await r.page.click('[data-copy-prompt]');
                    await r.page.waitForTimeout(100);
                    const copyMsg = await r.page.innerText('.copy-status');
                    record(`YouTube embed tutorial + Copy Prompt (${link})`,
                        r.status === 200 && r.badResponses.length === 0 && copyMsg.length > 0,
                        `HTTP ${r.status}, copy="${copyMsg.trim()}"`);
                }
                await r.page.close();
            }
            record('Verified local media/fallback, rich guide & embed coverage',
                localMediaChecked >= 2 && richGuide && ytEmbed,
                `localMediaChecked=${localMediaChecked}, richGuide=${richGuide}, ytEmbed=${ytEmbed}`);
        }

        // 5. AI Deals + Contact Shop + Telegram QR modal + Tab focus trap
        {
            const r = await checkPage(context, '/deals');
            const body = await r.page.innerText('body');
            const hasTelegram = (await r.page.locator('a[href="https://t.me/AITOOLIFY_BOT"]').count()) > 0;
            await r.page.click('[data-open-qr-modal]');
            await r.page.waitForTimeout(150);
            const modalVisible = await r.page.locator('#telegram-qr-modal').isVisible();
            const qrOk = await r.page.evaluate(() => {
                const img = document.querySelector('#telegram-qr-modal img.qr-image');
                return Boolean(img && img.complete && img.naturalWidth > 0);
            });
            let trapped = true;
            for (let i = 0; i < 6; i++) {
                await r.page.keyboard.press('Tab');
                const inside = await r.page.evaluate(() => {
                    const modal = document.getElementById('telegram-qr-modal');
                    return Boolean(modal && modal.contains(document.activeElement));
                });
                if (!inside) trapped = false;
            }
            await r.page.keyboard.press('Escape');
            await r.page.waitForTimeout(100);
            const closedByEsc = !(await r.page.locator('#telegram-qr-modal').isVisible());

            record('AI Deals + Contact Shop + Telegram QR modal + Tab focus trap',
                r.status === 200 && r.badResponses.length === 0 && !r.metrics.hasVnd && body.includes('$')
                && hasTelegram && modalVisible && qrOk && trapped && closedByEsc,
                `imgs=${r.metrics.visibleImages}, qrDecoded=${qrOk}, focusTrapped=${trapped}, escClosed=${closedByEsc}`);
            await r.page.close();

            for (const [label, q] of [
                ['AI Deals cheapest + price-asc', '/deals?pricing=cheapest-plans&sort=price-asc'],
                ['AI Deals category + student-offers', '/deals?category=Video&pricing=student-offers'],
                ['AI Deals pagination page 2', '/deals?page=2']
            ]) {
                const rd = await checkPage(context, q);
                record(label, rd.status === 200 && rd.badResponses.length === 0 && rd.metrics.brokenImgs.length === 0, `HTTP ${rd.status}`);
                await rd.page.close();
            }
        }

        // 6. Auth pages & guest redirects
        {
            for (const p of ['/login', '/register', '/admin/login']) {
                const r = await checkPage(context, p);
                record(`Auth page ${p}`, r.status === 200 && r.badResponses.length === 0 && r.consoleErrors.length === 0 && !r.metrics.overflow, `HTTP ${r.status}`);
                await r.page.close();
            }
            const profRes = await context.request.get(BASE_URL + '/profile', { maxRedirects: 0 });
            const favRes = await context.request.get(BASE_URL + '/favorites', { maxRedirects: 0 });
            const admRes = await context.request.get(BASE_URL + '/admin', { maxRedirects: 0 });
            const admUsersRes = await context.request.get(BASE_URL + '/admin/users', { maxRedirects: 0 });
            record('Protected routes redirect guests',
                profRes.status() === 302 && favRes.status() === 302 && admRes.status() === 302 && admUsersRes.status() === 302,
                `/profile=${profRes.status()}, /favorites=${favRes.status()}, /admin=${admRes.status()}, /admin/users=${admUsersRes.status()}`);
        }

        // 7. Responsive layouts (Tablet 768px + Mobile 390px)
        {
            for (const [label, vp] of [['Tablet 768px', { width: 768, height: 1024 }], ['Mobile 390px', { width: 390, height: 844 }]]) {
                for (const p of ['/', '/tutorials', '/deals']) {
                    const r = await checkPage(context, p, { viewport: vp });
                    record(`Responsive ${label} ${p}`,
                        r.status === 200 && !r.metrics.overflow && r.badResponses.length === 0 && r.consoleErrors.length === 0,
                        `scrollWidth=${r.metrics.scrollWidth}/${r.metrics.innerWidth}`);
                    await r.page.close();
                }
            }
        }

        await context.close();
    } finally {
        await browser.close();
    }

    console.log(`\nSUMMARY: ${results.length - failures.length}/${results.length} passed, ${failures.length} failed.`);
    if (failures.length > 0) {
        console.error('FAILURES:\n - ' + failures.join('\n - '));
        process.exit(1);
    }
})();
