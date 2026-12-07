/**
 * Painel do Banco de Alimentos.
 *
 * Consome a API REST do MVP e mantém dois compromissos de acessibilidade:
 * todo retorno do servidor é anunciado em uma região aria-live, e o resumo
 * do estoque pode ser lido em voz alta para voluntários com baixa visão
 * ou baixa alfabetização.
 */
(() => {
  'use strict';

  const API = '/api';
  const SITUACOES = {
    VENCIDO: { texto: 'Vencido', classe: 'selo--vencido' },
    CRITICO: { texto: 'Vence em 7 dias', classe: 'selo--critico' },
    ATENCAO: { texto: 'Vence em 30 dias', classe: 'selo--atencao' },
    OK: { texto: 'Em dia', classe: 'selo--ok' }
  };

  const $ = (id) => document.getElementById(id);
  const status = $('status');

  let ultimoResumo = null;

  const numero = (valor, casas = 0) =>
    Number(valor ?? 0).toLocaleString('pt-BR', {
      minimumFractionDigits: casas,
      maximumFractionDigits: casas
    });

  const data = (iso) =>
    iso ? new Date(`${iso}T00:00:00`).toLocaleDateString('pt-BR') : 'não perecível';

  function anunciar(mensagem, erro = false) {
    status.textContent = mensagem;
    status.style.color = erro ? 'var(--vermelho)' : 'var(--verde)';
  }

  async function pedir(caminho, opcoes) {
    const resposta = await fetch(`${API}${caminho}`, opcoes);
    const corpo = resposta.status === 204 ? null : await resposta.json();
    if (!resposta.ok) {
      const detalhes = corpo?.detalhes?.length ? ` ${corpo.detalhes.join(' ')}` : '';
      throw new Error(`${corpo?.mensagem ?? 'Falha na requisição.'}${detalhes}`);
    }
    return corpo;
  }

  /* ---------------- render ---------------- */

  function pintarResumo(resumo) {
    ultimoResumo = resumo;
    $('kpi-alimentos').textContent = numero(resumo.alimentosEmEstoque);
    $('kpi-kg').textContent = numero(resumo.totalKg, 1);
    $('kpi-litros').textContent = numero(resumo.totalLitros, 1);
    $('kpi-alertas').textContent = numero(resumo.itensEmAlerta);
    $('kpi-entregas').textContent = numero(resumo.beneficiariosAtendidos);
  }

  function pintarEstoque(saldos) {
    const corpo = $('tabela-estoque');
    const disponiveis = saldos.filter((s) => Number(s.quantidadeDisponivel) > 0);

    if (disponiveis.length === 0) {
      corpo.innerHTML = '<tr><td colspan="5" class="vazio">Nenhum alimento em estoque no momento.</td></tr>';
      return;
    }

    corpo.innerHTML = disponiveis
      .map((saldo) => {
        const situacao = SITUACOES[saldo.situacao] ?? SITUACOES.OK;
        return `<tr>
          <td class="alimento">${saldo.nome}</td>
          <td>${saldo.categoria.toLowerCase()}</td>
          <td class="num">${numero(saldo.quantidadeDisponivel, 1)} ${saldo.unidade}</td>
          <td>${data(saldo.proximaValidade)}</td>
          <td><span class="selo ${situacao.classe}">${situacao.texto}</span></td>
        </tr>`;
      })
      .join('');
  }

  function pintarSelects(alimentos) {
    const opcoes = alimentos
      .map((a) => `<option value="${a.id}">${a.nome} (${a.unidade})</option>`)
      .join('');
    $('doacao-alimento').innerHTML = opcoes;
    $('entrega-alimento').innerHTML = opcoes;
  }

  async function recarregar() {
    const [resumo, saldos, alimentos] = await Promise.all([
      pedir('/estoque/resumo'),
      pedir('/estoque'),
      pedir('/alimentos')
    ]);
    pintarResumo(resumo);
    pintarEstoque(saldos);
    pintarSelects(alimentos);
  }

  /* ---------------- acessibilidade: leitura por voz ---------------- */

  function frase(resumo) {
    return [
      `O banco tem hoje ${numero(resumo.alimentosEmEstoque)} alimentos diferentes em estoque.`,
      `São ${numero(resumo.totalKg, 1)} quilos e ${numero(resumo.totalLitros, 1)} litros disponíveis.`,
      resumo.itensEmAlerta > 0
        ? `Atenção: ${numero(resumo.itensEmAlerta)} ${resumo.itensEmAlerta === 1 ? 'alimento precisa' : 'alimentos precisam'} sair nos próximos sete dias.`
        : 'Nenhum alimento está perto do vencimento.',
      `Já foram realizadas ${numero(resumo.beneficiariosAtendidos)} entregas.`
    ].join(' ');
  }

  function lerResumo() {
    if (!ultimoResumo) {
      anunciar('Os totais ainda estão carregando.', true);
      return;
    }

    const texto = frase(ultimoResumo);
    const painel = $('leitor');
    const botao = $('btn-voz');

    $('leitor-texto').textContent = texto;
    painel.hidden = false;
    painel.setAttribute('aria-hidden', 'false');
    botao.setAttribute('aria-busy', 'true');
    anunciar('Lendo o resumo do estoque em voz alta.');

    const encerrar = () => {
      botao.setAttribute('aria-busy', 'false');
    };

    if (!('speechSynthesis' in window)) {
      // Sem voz no navegador, o texto permanece visível como alternativa equivalente.
      encerrar();
      return;
    }

    window.speechSynthesis.cancel();
    const fala = new SpeechSynthesisUtterance(texto);
    fala.lang = 'pt-BR';
    fala.rate = 0.95;
    fala.onend = encerrar;
    fala.onerror = encerrar;
    window.speechSynthesis.speak(fala);
  }

  function alternar(botao, classe, ligado, desligado) {
    const ativo = botao.getAttribute('aria-pressed') === 'true';
    botao.setAttribute('aria-pressed', String(!ativo));
    document.body.classList.toggle(classe, !ativo);
    anunciar(!ativo ? ligado : desligado);
  }

  /* ---------------- formulários ---------------- */

  function mostrarErro(campo, mensagem) {
    const alvo = $(campo);
    alvo.textContent = mensagem;
    alvo.hidden = false;
  }

  function limparErro(campo) {
    const alvo = $(campo);
    alvo.textContent = '';
    alvo.hidden = true;
  }

  async function enviarDoacao(evento) {
    evento.preventDefault();
    limparErro('erro-doacao');

    const corpo = {
      nomeDoador: $('doador').value,
      dataRecebimento: new Date().toISOString().slice(0, 10),
      itens: [{
        alimentoId: Number($('doacao-alimento').value),
        quantidade: Number($('doacao-quantidade').value),
        validade: $('doacao-validade').value || null
      }]
    };

    try {
      await pedir('/doacoes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corpo)
      });
      evento.target.reset();
      await recarregar();
      anunciar('Doação registrada e estoque atualizado.');
    } catch (erro) {
      mostrarErro('erro-doacao', erro.message);
      anunciar(erro.message, true);
    }
  }

  async function enviarEntrega(evento) {
    evento.preventDefault();
    limparErro('erro-entrega');

    const corpo = {
      beneficiario: $('beneficiario').value,
      data: new Date().toISOString().slice(0, 10),
      itens: [{
        alimentoId: Number($('entrega-alimento').value),
        quantidade: Number($('entrega-quantidade').value)
      }]
    };

    try {
      await pedir('/distribuicoes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corpo)
      });
      evento.target.reset();
      await recarregar();
      anunciar('Entrega registrada e saldo atualizado.');
    } catch (erro) {
      mostrarErro('erro-entrega', erro.message);
      anunciar(erro.message, true);
    }
  }

  /* ---------------- início ---------------- */

  $('btn-voz').addEventListener('click', lerResumo);
  $('btn-contraste').addEventListener('click', (e) =>
    alternar(e.currentTarget, 'contraste', 'Alto contraste ativado.', 'Alto contraste desativado.'));
  $('btn-fonte').addEventListener('click', (e) =>
    alternar(e.currentTarget, 'fonte-ampliada', 'Fonte ampliada.', 'Fonte no tamanho padrão.'));
  $('form-doacao').addEventListener('submit', enviarDoacao);
  $('form-entrega').addEventListener('submit', enviarEntrega);

  recarregar()
    .then(() => anunciar('Painel atualizado.'))
    .catch((erro) => anunciar(`Não foi possível carregar o painel: ${erro.message}`, true));
})();
