/**
 * Captura as evidências visuais do MVP em execução.
 *
 * Sobe o navegador contra a aplicação já rodando em http://localhost:8080
 * e grava três telas: o painel completo, o recurso de acessibilidade em uso
 * e uma regra de negócio bloqueando a operação.
 */
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';

const BASE = 'http://localhost:8080';
const SAIDA = 'docs/evidencias';

mkdirSync(SAIDA, { recursive: true });

const navegador = await chromium.launch();
const contexto = await navegador.newContext({
  viewport: { width: 1440, height: 1000 },
  deviceScaleFactor: 2,
  locale: 'pt-BR'
});
const pagina = await contexto.newPage();

async function esperarPainel() {
  await pagina.goto(BASE, { waitUntil: 'networkidle' });
  await pagina.waitForFunction(() => {
    const kpi = document.getElementById('kpi-alimentos');
    return kpi && kpi.textContent.trim() !== '—';
  }, { timeout: 30000 });
  await pagina.waitForTimeout(500);
}

/* 1 — painel completo */
await esperarPainel();
await pagina.screenshot({ path: `${SAIDA}/01-painel-completo.png`, fullPage: true });
console.log('ok 01-painel-completo.png');

/* 2 — recurso de acessibilidade: leitura por voz dos totais */
await pagina.click('#btn-voz');
await pagina.waitForSelector('#leitor:not([hidden])', { timeout: 10000 });
await pagina.waitForTimeout(800);
await pagina.screenshot({ path: `${SAIDA}/02-acessibilidade-leitura-por-voz.png` });
console.log('ok 02-acessibilidade-leitura-por-voz.png');

/* 2b — alto contraste, com a leitura ainda visível */
await pagina.click('#btn-contraste');
await pagina.waitForTimeout(600);
await pagina.screenshot({ path: `${SAIDA}/03-alto-contraste.png`, fullPage: true });
console.log('ok 03-alto-contraste.png');
await pagina.click('#btn-contraste');
await pagina.waitForTimeout(400);

/* 3 — regra de negócio: entrega acima do saldo é bloqueada */
await esperarPainel();
await pagina.fill('#beneficiario', 'Casa de Apoio Vila Nova');
await pagina.fill('#entrega-quantidade', '9999');
await pagina.click('#form-entrega button[type="submit"]');
await pagina.waitForSelector('#erro-entrega:not([hidden])', { timeout: 10000 });
await pagina.locator('#form-entrega').scrollIntoViewIfNeeded();
await pagina.waitForTimeout(600);
await pagina.screenshot({ path: `${SAIDA}/04-regra-saldo-insuficiente.png` });
console.log('ok 04-regra-saldo-insuficiente.png');

await navegador.close();
