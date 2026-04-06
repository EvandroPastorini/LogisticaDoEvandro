import { chromium, request as playwrightRequest } from 'playwright-core';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const chromePath = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const baseUrl = 'http://localhost:8081';
const imagesDir = path.join(__dirname, 'images');

const browser = await chromium.launch({
  headless: true,
  executablePath: chromePath,
  args: ['--disable-gpu', '--hide-scrollbars']
});

const context = await browser.newContext({
  viewport: { width: 1440, height: 1500 },
  deviceScaleFactor: 1
});

const page = await context.newPage();

const requestContext = await playwrightRequest.newContext({
  baseURL: baseUrl
});

const loginResponse = await requestContext.post('/api/v1/auth/login', {
  data: {
    email: 'admin@invoice.com',
    password: '123456'
  }
});

if (!loginResponse.ok()) {
  throw new Error(`Falha ao autenticar para capturas: ${loginResponse.status()}`);
}

const loginJson = await loginResponse.json();
const token = loginJson.accessToken;

async function waitForSwagger() {
  await page.goto(`${baseUrl}/swagger-ui/index.html`, { waitUntil: 'domcontentloaded' });
  await page.waitForSelector('.swagger-ui');
  await page.waitForTimeout(1200);
}

async function getOpblock(method, pathValue) {
  const index = await page.locator('.opblock').evaluateAll((nodes, target) => {
    return nodes.findIndex(node => {
      const method = node.querySelector('.opblock-summary-method')?.textContent?.trim();
      const path = node.querySelector('.opblock-summary-path')?.textContent?.trim();
      return method === target.method && path === target.pathValue;
    });
  }, { method, pathValue });

  if (index === -1) {
    throw new Error(`Endpoint não encontrado no Swagger: ${method} ${pathValue}`);
  }

  return page.locator('.opblock').nth(index);
}

async function screenshotDockerGuide() {
  await page.goto(`file://${path.join(__dirname, 'docker-guia.html')}`, { waitUntil: 'load' });
  await page.screenshot({
    path: path.join(imagesDir, '01-docker-como-subir.png'),
    fullPage: true
  });
}

async function screenshotSwaggerHome() {
  await waitForSwagger();
  await page.screenshot({
    path: path.join(imagesDir, '02-swagger-home.png'),
    fullPage: true
  });
}

async function screenshotSwaggerLogin() {
  await waitForSwagger();
  const loginBlock = await getOpblock('POST', '/api/v1/auth/login');
  await loginBlock.locator('.opblock-summary').click();
  await page.waitForTimeout(500);
  await loginBlock.screenshot({
    path: path.join(imagesDir, '03-swagger-login-endpoint.png')
  });
}

async function authorizeSwagger() {
  await waitForSwagger();
  await page.getByRole('button', { name: 'Authorize' }).first().click();
  const modal = page.locator('.dialog-ux').first();
  await modal.waitFor({ state: 'visible' });
  const input = modal.locator('input').first();

  await input.fill('cole-aqui-o-seu-token-jwt');
  await modal.screenshot({
    path: path.join(imagesDir, '04-swagger-authorize-modal.png')
  });

  await input.fill(token);
  await modal.locator('button.authorize').click();
  await page.waitForTimeout(700);

  const doneButton = modal.locator('button').filter({ hasText: /close|done/i }).first();
  if (await doneButton.count()) {
    await doneButton.click();
    await page.waitForTimeout(300);
  }
}

async function screenshotProtectedInvoices() {
  await authorizeSwagger();

  const invoicesBlock = await getOpblock('GET', '/api/v1/invoices');
  await invoicesBlock.locator('.opblock-summary').click();
  await page.waitForTimeout(400);

  const tryOut = invoicesBlock.locator('button').filter({ hasText: /try it out/i }).first();
  if (await tryOut.count()) {
    await tryOut.click();
    await page.waitForTimeout(200);
  }

  const execute = invoicesBlock.locator('button').filter({ hasText: /^execute$/i }).first();
  await execute.click();
  await page.waitForTimeout(1500);

  await invoicesBlock.evaluate(node => {
    node.querySelectorAll('.curl').forEach(element => {
      element.remove();
    });
  });

  await invoicesBlock.screenshot({
    path: path.join(imagesDir, '05-swagger-invoices-execute.png')
  });
}

await screenshotDockerGuide();
await screenshotSwaggerHome();
await screenshotSwaggerLogin();
await screenshotProtectedInvoices();

await requestContext.dispose();
await context.close();
await browser.close();
