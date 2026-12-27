// Run with Playwright and a locally installed Chrome. Uses only the local demo.
const { chromium } = require('playwright');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const directory = path.resolve(__dirname, '../docs/screenshots');
const origin = process.env.BASE_URL || 'http://localhost:8080';
const skipScreenshots = process.env.SKIP_SCREENSHOTS === 'true';
async function run() {
    if (!skipScreenshots) fs.mkdirSync(directory, { recursive: true });
    const browser = await chromium.launch({ channel: 'chrome' });
    try {
        const context = await browser.newContext({ viewport: { width: 1440, height: 960 },
            locale: 'en-US', permissions: ['clipboard-read', 'clipboard-write'] });
        const page = await context.newPage();
        page.setDefaultTimeout(15000);
        async function visit(route) {
            const response = await page.goto(origin + route, { waitUntil: 'domcontentloaded' });
            assert.equal(response.status(), 200);
        }
        async function capture(name) {
            if (skipScreenshots) return;
            await page.evaluate(() => document.fonts.ready);
            await page.screenshot({ path: path.join(directory, name + '.png') });
        }
        for (const theme of ['light', 'dark']) {
            await visit('/register');
            await page.locator('#theme-preference').selectOption(theme);
            assert.equal(await page.locator('html').getAttribute('lang'), 'en');
            await page.getByLabel('Full name', {exact: true}).fill('Localization Check');
            await page.getByLabel('Username', {exact: true}).fill('invalid username');
            await page.getByLabel('Email', {exact: true}).fill('invalid-form@example.invalid');
            await page.getByLabel('Password', {exact: true}).fill('weakpass');
            await page.getByLabel('Confirm password', {exact: true}).fill('different');
            const toggle = page.getByRole('button', {name: 'Show password', exact: true}).first();
            await toggle.click();
            await page.getByRole('button', {name: 'Hide password', exact: true}).click();
            await page.getByRole('button', {name: 'Create an account'}).click();
            const errors = await page.locator('.field-error').allTextContents();
            assert.ok(errors.some(text => text.includes('Use only A–Z')));
            assert.ok(errors.some(text => text.includes('Include A–Z')));
            assert.ok(errors.includes('The passwords do not match.'));
            for (const route of ['/login', '/admin/login']) {
                await visit(route);
                await page.locator('#username').fill('invalid-example-account');
                await page.locator('#password').fill('incorrect-password');
                await page.locator('main button[type=submit]').click();
                assert.match(await page.locator('main .alert').innerText(), /Incorrect username/);
                assert.equal(await page.locator('html').getAttribute('data-bs-theme'), theme);
            }
            await visit('/?search=localization-qa-no-match');
            assert.ok(await page.getByRole('heading', {name: 'No tutorials found'}).isVisible());
            await visit('/deals?search=localization-qa-no-match');
            assert.ok(await page.getByRole('heading', {name: 'No matching tools found'}).isVisible());
        }
        await page.locator('#theme-preference').selectOption('light');
        console.log('PASS English registration, sign-in errors, and empty searches in light and dark');
        await visit('/');
        assert.ok(await page.locator('.tutorial-card').count() >= 5);
        assert.ok(await page.locator('.deal-card').count() > 0);
        await page.locator('.hero-art img').evaluate(img => img.decode());
        await capture('home-desktop');
        const detail = await page.locator('.tutorial-card h3 a').first().getAttribute('href');
        assert.ok(detail && detail.startsWith('/tutorials/'), 'Expected tutorial detail link');
        console.log('PASS home and artwork');
        async function filter(section, category, cards, title, empty, expectedParam = category) {
            await visit(section);
            await page.locator('.pills').getByText(category, {exact:true}).click();
            const filtered = page.locator(cards);
            assert.ok(await filtered.count() > 0);
            const text = await filtered.first().locator(title).innerText();
            const search = page.locator('.searchbox input:not([type=hidden])');
            await search.fill(text);
            await page.locator('.searchbox button').click();
            assert.equal(await filtered.count(), 1);
            assert.ok(decodeURIComponent(page.url().replaceAll('+',' ')).includes(expectedParam));
            await search.fill('qa-no-match-988123');
            await page.locator('.searchbox button').click();
            assert.equal(await filtered.count(), 0);
            assert.ok(await page.getByText(empty).isVisible());
        }
        await filter('/', 'Music AI', '.tutorial-card', 'h3', 'No tutorials found');
        console.log('PASS tutorial filters, combined search and empty state');
        await visit(detail);
        assert.ok(await page.locator('.step-list li').count() > 1);
        await capture('tutorial-detail');
        await page.getByRole('button',{name:'Watch demo video'}).click();
        assert.ok((await page.locator('iframe').getAttribute('src')).startsWith('https://www.youtube-nocookie.com/embed/'));
        assert.ok(await page.locator('.video-help a').isVisible());
        console.log('PASS tutorial detail and trusted video links');
        const copy = page.locator('[data-copy-prompt]');
        const prompt = await page.locator('#prompt-text').textContent();
        await copy.click();
        await page.getByText('Prompt copied.').waitFor();
        assert.equal(await page.evaluate(() => navigator.clipboard.readText()), prompt);
        console.log('PASS real clipboard readback');
        await page.evaluate(() => {
            Object.defineProperty(navigator, 'clipboard', {configurable:true, value:undefined});
            document.querySelector('.copy-status').textContent = '';
        });
        await copy.click();
        await page.getByText('Prompt copied.').waitFor();
        await page.evaluate(() => { document.execCommand = () => false; });
        await copy.click();
        assert.match(await page.locator('.copy-status').innerText(), /Copy command/);
        assert.equal(await page.evaluate(() => window.getSelection().toString()), prompt);
        console.log('PASS clipboard fallback and manual selection');
        await visit('/deals');
        assert.ok(await page.locator('.deal-card').count() >= 6);
        assert.ok((await page.locator('.ref-link').evaluateAll(links => links.map(x => x.href))).every(url => url.startsWith('https://')));
        await capture('deals-desktop');
        await filter('/deals', 'Voice AI', '.deal-card', 'h3', 'No matching tools found', 'Voice');
        console.log('PASS deals, references, combined search and empty state');
        for (const width of [390,768]) {
            await page.setViewportSize({width, height:844});
            for (const route of ['/', '/deals', detail]) {
                await visit(route);
                assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
                if (width === 390 && route === '/') await capture('home-mobile');
            }
        }
        console.log('PASS mobile and tablet layouts');
        await page.setViewportSize({width:1440, height:960});
        await visit('/admin');
        assert.ok(page.url().includes('/admin/login'));
        await capture('login');
        console.log('PASS guest authentication redirect');
        if (process.env.AIHUB_ADMIN_USERNAME && process.env.AIHUB_ADMIN_PASSWORD) {
            await page.locator('#username').fill(process.env.AIHUB_ADMIN_USERNAME);
            await page.locator('#password').fill(process.env.AIHUB_ADMIN_PASSWORD);
            await page.getByRole('button',{name:'Sign in'}).click();
            await page.locator('.dashboard-grid').waitFor();
            await capture('admin-dashboard');
            for (const group of ['tutorials','deals']) {
                await visit('/admin/' + group);
                const before = await page.locator('tbody tr').count();
                assert.ok(before > 0);
                page.once('dialog',dialog => dialog.dismiss());
                await page.locator('[data-confirm-delete] button').first().click();
                assert.equal(await page.locator('tbody tr').count(),before);
                await visit('/admin/' + group + '/new');
                assert.ok(await page.locator('.editor form').isVisible());
            }
            await page.getByRole('button',{name:'Sign out'}).click();
            await visit('/admin');
            assert.ok(page.url().includes('/admin/login'));
            console.log('PASS admin login, lists, deletion cancellation, forms and logout');
        }
        assert.equal((await page.goto(origin + '/tutorials/9223372036854775807')).status(),404);
        console.log('PASS missing tutorial 404');
    } finally {
        await browser.close();
    }
}
run().catch(error => { console.error(error.message); process.exitCode=1; });
