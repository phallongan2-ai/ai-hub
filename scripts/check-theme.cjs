// Run against the local, seeded AI Hub with Google Chrome and Playwright.
// Supply an existing administrator via process environment. All application writes are limited to login/logout.
const assert = require('node:assert/strict');
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const { chromium } = require('playwright');

const origin = 'http://localhost:8080';
const select = '#theme-preference';
const screenshots = path.resolve(__dirname, '../docs/screenshots');
const options = { channel: 'chrome', colorScheme: 'light', locale: 'en-US', viewport: { width: 1440, height: 960 } };
const adminName = process.env.AIHUB_ADMIN_USERNAME;
const adminPassword = process.env.AIHUB_ADMIN_PASSWORD;
delete process.env.AIHUB_ADMIN_USERNAME;
delete process.env.AIHUB_ADMIN_PASSWORD;

async function launch(profile, errors) {
    const context = await chromium.launchPersistentContext(profile, options);
    context.setDefaultTimeout(8000);
    function observe(page) {
        page.on('pageerror', error => errors.push(error.message));
        page.on('console', message => {
            if (message.type() !== 'error') return;
            // Chromium writes this network message for the intentional missing-tutorial check.
            const missingTutorial = message.location().url === origin + '/tutorials/9223372036854775807';
            if (!(missingTutorial && message.text().includes('404'))) errors.push(message.text());
        });
    }
    context.pages().forEach(observe);
    context.on('page', observe);
    await context.addInitScript(() => {
        window.themeChangesForQA = [];
        function record() {
            const theme = document.documentElement?.dataset.bsTheme;
            if (theme && window.themeChangesForQA.at(-1)?.theme !== theme) {
                window.themeChangesForQA.push({ theme, time: performance.now() });
            }
        }
        new MutationObserver(record).observe(document, {
            subtree: true, childList: true, attributes: true, attributeFilter: ['data-bs-theme']
        });
        record();
    });
    return context;
}

async function visit(page, route, status = 200) {
    const response = await page.goto(origin + route, { waitUntil: 'domcontentloaded' });
    assert.equal(response.status(), status, route);
    assert.equal(new URL(page.url()).pathname, route, 'Unexpected redirect from ' + route);
}

async function expectTheme(page, preference, effective) {
    await page.waitForFunction(([choice, theme]) => {
        const root = document.documentElement;
        return root.dataset.bsTheme === theme && root.dataset.themePreference === choice
            && document.querySelector('#theme-preference')?.value === choice;
    }, [preference, effective]);
    assert.equal(await page.locator(effective === 'dark' ? '.theme-moon' : '.theme-sun').isVisible(), true);
    assert.equal(await page.locator(effective === 'dark' ? '.theme-sun' : '.theme-moon').isVisible(), false);
}

async function choose(page, choice, effective = choice) {
    await page.locator(select).selectOption(choice);
    await expectTheme(page, choice, effective);
}

async function checkFirstPaint(page, expected) {
    await page.waitForFunction(() => performance.getEntriesByName('first-paint').length > 0);
    const paintedTheme = await page.evaluate(() => {
        const paint = performance.getEntriesByName('first-paint')[0].startTime;
        return window.themeChangesForQA.filter(entry => entry.time <= paint).at(-1)?.theme;
    });
    assert.equal(paintedTheme, expected, 'Effective theme observed at Chrome first-paint');
}

async function screenshotHome(page, theme) {
    await choose(page, theme);
    await page.evaluate(async () => {
        await document.fonts.ready;
        await Promise.all([...document.images].filter(image => image.loading !== 'lazy').map(image => image.decode()));
    });
    await page.screenshot({ path: path.join(screenshots, 'home-' + theme + '.png'), animations: 'disabled' });
    return page.locator('body').evaluate(body => getComputedStyle(body).backgroundColor);
}

async function checkHeader(page, widths) {
    for (const width of widths) {
        await page.setViewportSize({ width, height: 844 });
        const problem = await page.locator('.topbar').evaluate(nav => {
            if (document.documentElement.scrollWidth > innerWidth) return 'Horizontal document overflow';
            const nodes = [...nav.querySelectorAll('a, button, .theme-switch')];
            const bounds = nodes.map(node => ({ name: node.innerText || node.className, rect: node.getBoundingClientRect() }))
                .filter(node => node.rect.width && node.rect.height);
            for (const [index, item] of bounds.entries()) {
                const a = item.rect;
                if (a.left < -1 || a.right > innerWidth + 1) return 'Clipped ' + item.name;
                for (const next of bounds.slice(index + 1)) {
                    const b = next.rect;
                    if (Math.min(a.right, b.right) - Math.max(a.left, b.left) > 1
                        && Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top) > 1) {
                        return 'Overlapping ' + item.name + ' / ' + next.name;
                    }
                }
            }
            return '';
        });
        assert.equal(problem, '', 'Header at ' + width + 'px: ' + problem);
        assert.ok(await page.locator(select).isVisible());
    }
    await page.setViewportSize(options.viewport);
}

async function checkMotion(page) {
    await page.emulateMedia({ reducedMotion: 'reduce' });
    const maximum = await page.evaluate(() => {
        const durations = [...document.querySelectorAll('html, body, .theme-switch, .theme-icon, .theme-switch select')]
            .flatMap(node => {
                const style = getComputedStyle(node);
                return [style.animationDuration, style.transitionDuration];
            })
            .flatMap(value => value.split(',').map(time => parseFloat(time)));
        return Math.max(...durations);
    });
    assert.ok(maximum <= 0.001, 'Animation/transition still active in reduced-motion mode');
    await page.emulateMedia({ reducedMotion: 'no-preference' });
}

async function checkGuest(page, context) {
    await visit(page, '/');
    await expectTheme(page, 'system', 'light');
    await checkFirstPaint(page, 'light');
    await page.emulateMedia({ colorScheme: 'dark' });
    await expectTheme(page, 'system', 'dark');
    assert.equal(await page.locator(select + ' option').count(), 3);
    const marker = await page.evaluate(() => (window.themeQADocument = crypto.randomUUID()));
    const darkBackground = await screenshotHome(page, 'dark');
    const lightBackground = await screenshotHome(page, 'light');
    assert.notEqual(darkBackground, lightBackground, 'Body must visibly change color');
    assert.equal(await page.evaluate(() => window.themeQADocument), marker, 'Theme switch must keep current document');
    console.log('PASS automatic system changes, visible palettes, no navigation, two home screenshots');

    await page.emulateMedia({ colorScheme: 'light' });
    await choose(page, 'dark');
    await page.emulateMedia({ colorScheme: 'dark' });
    await page.emulateMedia({ colorScheme: 'light' });
    await expectTheme(page, 'dark', 'dark');
    await page.reload();
    await expectTheme(page, 'dark', 'dark');
    await checkFirstPaint(page, 'dark');
    const detail = await page.locator('.tutorial-card').first().getAttribute('href');
    for (const theme of ['light', 'dark']) {
        await choose(page, theme);
        for (const route of ['/deals', detail, '/register', '/login', '/admin/login']) {
            await visit(page, route);
            await expectTheme(page, theme, theme);
        }
        await visit(page, '/tutorials/9223372036854775807', 404);
        await expectTheme(page, theme, theme);
    }
    console.log('PASS saved choice before first paint, reload, public pages, account forms and error page');

    await visit(page, '/');
    const header = page.locator('.topbar');
    assert.equal(await header.getByRole('combobox', { name: 'Choose theme' }).count(), 1);
    for (const href of ['/', '/deals', '/login', '/register']) {
        assert.ok(await header.locator('a[href="' + href + '"]').first().isVisible(), 'Missing guest link ' + href);
    }
    await checkHeader(page, [320, 390, 520, 768, 1024, 1440]);
    await page.setViewportSize({ width: 390, height: 844 });
    await header.locator('a[href="/deals"]').click();
    await page.waitForURL(origin + '/deals');
    await expectTheme(page, 'dark', 'dark');
    await header.locator('a[href="/login"]').click();
    await page.waitForURL(origin + '/login');
    assert.ok(await page.locator('#username').isVisible());
    await header.locator('a[href="/"]').first().click();
    await page.waitForURL(origin + '/');
    await page.setViewportSize(options.viewport);
    for (let count = 0; count < 14; count++) {
        await page.keyboard.press('Tab');
        if (await page.locator(select).evaluate(node => node === document.activeElement)) break;
    }
    assert.ok(await page.locator(select).evaluate(node => node.matches(':focus-visible')));
    const lastOption = await page.locator(select + ' option').last().getAttribute('value');
    assert.equal(lastOption, 'system');
    await page.keyboard.press('End');
    await expectTheme(page, 'system', 'light');
    await checkMotion(page);
    console.log('PASS guest links, tab/keyboard operation, six header widths and reduced motion');

    const second = await context.newPage();
    try {
        await visit(second, '/deals');
        await choose(page, 'light');
        await expectTheme(second, 'light', 'light');
        await choose(second, 'dark');
        await expectTheme(page, 'dark', 'dark');
        assert.equal(await page.evaluate(() => localStorage.getItem('aihub-theme')), 'dark');
    } finally {
        await second.close();
    }
    console.log('PASS preference shared between open tabs and saved on disk');
}

async function checkAdmin(page) {
    await visit(page, '/admin/login');
    await page.locator('#username').fill(adminName);
    await page.locator('#password').fill(adminPassword);
    await page.locator('main form button[type="submit"]').click();
    await page.waitForURL(origin + '/admin');
    const routes = ['/admin', '/admin/tutorials', '/admin/deals', '/admin/tutorials/new', '/admin/deals/new', '/profile'];
    for (const kind of ['tutorials', 'deals']) {
        await visit(page, '/admin/' + kind);
        routes.push(await page.locator('main a[href$="/edit"]').first().getAttribute('href'));
    }
    for (const theme of ['dark', 'light']) {
        await choose(page, theme);
        for (const route of routes) {
            await visit(page, route);
            await expectTheme(page, theme, theme);
            assert.ok(await page.locator('main h1').isVisible());
            if (route === '/profile') {
                for (const name of ['Browse AI Combo Tutorials', 'Browse AI Deals']) {
                    assert.ok(await page.getByRole('link', {name, exact: true}).isVisible());
                }
            }
        }
    }
    await checkHeader(page, [320, 390, 768, 1024]);
    await visit(page, '/admin');
    await page.locator('form[action="/admin/logout"] button').click();
    await page.waitForURL(url => url.pathname === '/admin/login');
    await expectTheme(page, 'light', 'light');
    assert.ok(await page.locator('.topbar a[href="/login"]').isVisible());
    console.log('PASS login, both palettes across dashboard, lists, create/edit forms and profile, logout');
}

async function run() {
    assert.ok(adminName && adminPassword, 'Supply AIHUB_ADMIN_USERNAME and AIHUB_ADMIN_PASSWORD for the local demo.');
    const parent = await fs.realpath(os.tmpdir());
    const profile = await fs.mkdtemp(path.join(parent, 'aihub-theme-qa-'));
    const errors = [];
    let context;
    try {
        await fs.mkdir(screenshots, { recursive: true });
        context = await launch(profile, errors);
        await checkGuest(context.pages()[0], context);
        await context.close();
        context = await launch(profile, errors);
        const page = context.pages()[0];
        await visit(page, '/');
        await expectTheme(page, 'dark', 'dark');
        await checkFirstPaint(page, 'dark');
        console.log('PASS saved dark preference after Chrome process closes and reopens');
        await checkAdmin(page);
        await context.addInitScript(() => {
            Object.defineProperty(window, 'localStorage', { get() { throw new DOMException('Storage blocked', 'SecurityError'); } });
        });
        await visit(page, '/');
        await expectTheme(page, 'system', 'light');
        await choose(page, 'dark');
        await choose(page, 'system', 'light');
        await page.emulateMedia({ colorScheme: 'dark' });
        await expectTheme(page, 'system', 'dark');
        assert.deepEqual(errors, [], 'Browser console or JavaScript errors');
        console.log('PASS blocked localStorage, system fallback and clean browser console');
    } finally {
        if (context) await context.close();
        const absolute = await fs.realpath(profile);
        if (path.dirname(absolute) !== parent || !path.basename(absolute).startsWith('aihub-theme-qa-')) {
            throw new Error('Unexpected browser profile path during cleanup.');
        }
        await fs.rm(absolute, { recursive: true, maxRetries: 3, retryDelay: 200 });
    }
}

run().catch(error => {
    console.error(error.message);
    process.exitCode = 1;
});
