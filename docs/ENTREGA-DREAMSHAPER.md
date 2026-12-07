# Entrega — Resultado do Projeto (DreamShaper)

Texto pronto para colar em cada seção do documento **Resultado do Projeto**, na ordem em que a plataforma pede.
Ao lado de cada seção está o print que precisa ser anexado e onde capturá-lo.

> **Pré-requisito:** rodar `scripts/publicar-no-github.sh` (ou `scripts\publicar-no-github.ps1`).
> Enquanto o repositório não estiver no ar, os links abaixo não abrem e os prints não existem.

---

## 1. CAPA

**Título:** Banco de Alimentos — MVP de controle de doações e estoque
**Subtítulo:** Experiência Prática III · Projeto de Software
**ODS:** 2 — Fome Zero e Agricultura Sustentável

## 2. IDENTIFICAÇÃO DO ALUNO

- **Nome:** José Elias de Oliveira Lopes
- **Curso:** Análise e Desenvolvimento de Sistemas
- **Instituição:** Universidade Cruzeiro do Sul
- **Semestre:** 3º

## 3. CONFIGURAÇÃO DO REPOSITÓRIO ✅ campo de texto já preenchido

**Link:**
```
https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp
```

**Print:** página inicial do repositório, com o README visível e o selo **Public** ao lado do nome.
Capture em `https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp`.

## 4. REGISTRO DE HISTÓRICO DE COMMITS

**Print:** `https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp/commits/main`
(enquadre os 9 commits na mesma tela).

**Texto:**

O histórico segue o padrão de *commits* semânticos, com prefixo de tipo e escopo, de modo que cada registro descreva uma unidade de trabalho completa e revisável isoladamente. São 9 commits:

1. `chore: estrutura inicial do projeto Spring Boot 3.3 com Java 21` — pom com Web, Data JPA, Validation, H2 e JaCoCo.
2. `feat(dominio): modela alimentos, doacoes e distribuicoes` — entidades com itens por lote e validade.
3. `feat(estoque): calcula saldo derivado e alertas de validade` — regras de negócio do estoque.
4. `feat(api): expoe endpoints REST de doacao, entrega e estoque` — controllers, validação e tratamento de erro.
5. `feat(painel): interface acessivel com leitura por voz dos totais` — recurso de acessibilidade do MVP.
6. `test: cobre regras de negocio e fluxo ponta a ponta` — 18 testes unitários e de integração.
7. `ci: adiciona pipeline de build, testes e cobertura` — GitHub Actions.
8. `docs: descreve o problema, o ODS 2 e os recursos de acessibilidade` — README.
9. `docs: registra descricao do PR e os comentarios de auto-revisao`.

A separação não é cosmética: o commit de domínio não carrega API, e o commit de API não carrega testes. Isso permite que qualquer um dos passos seja revertido sem desfazer os outros, e torna o histórico legível como a própria linha do tempo de construção do MVP.

## 5. REVISÃO TÉCNICA E PULL REQUESTS

**Link do PR:** `https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp/pull/1`
**Print:** a página do PR, rolada até os dois comentários de auto-revisão aparecerem.

**Comentário 1 — refatoração e arquitetura:** conteúdo em `docs/auto-revisao-1.md`
**Comentário 2 — qualidade e segurança:** conteúdo em `docs/auto-revisao-2.md`

Os dois já são postados automaticamente pelo script de publicação.

## 6. EXECUÇÃO DE TESTES AUTOMATIZADOS

**Print:** terminal após `mvn verify`, com o bloco de resultados do Surefire visível
(`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` e `BUILD SUCCESS`).

**Campo de cobertura:** abra `target/site/jacoco/index.html` depois do `mvn verify` e use o percentual da coluna **Instructions**. O mesmo número aparece no resumo da execução do CI, em *Resumo da cobertura (JaCoCo)*.

**Texto:**

A suíte tem 18 testes em dois níveis. Os unitários isolam as regras de negócio com Mockito: cálculo de saldo descontando distribuições, escolha da validade mais próxima entre lotes, classificação por faixa (vencido, crítico em 7 dias, atenção em 30 dias), recusa de lote vencido, de quantidade zerada ou negativa, de doação sem itens e de alimento fora do catálogo, e o bloqueio de entrega acima do saldo. Os de integração sobem o contexto do Spring com H2 e percorrem o caminho completo — controller, serviço, repositório e banco — verificando que a doação entra no estoque, que a entrega reduz o saldo, que o lote vencido é recusado com a mensagem de negócio correta, que o item próximo do vencimento aparece nos alertas e que o resumo soma os totais por unidade de medida.

## 7. PIPELINE DE INTEGRAÇÃO CONTÍNUA

**Print:** `https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp/actions`
com a execução marcada em verde; abra o job **Build e testes** para mostrar os passos concluídos.

**Texto:**

O pipeline roda no GitHub Actions a cada push na `main` e a cada pull request. Ele prepara o JDK 21 com cache do Maven, compila o projeto, executa `mvn verify` — que roda os testes unitários e de integração e gera o relatório do JaCoCo —, calcula o percentual de cobertura a partir do CSV do relatório e publica esse número no resumo da execução, além de guardar os relatórios do Surefire e do JaCoCo como artefato. O efeito prático é que nenhum código entra na `main` sem ter sido compilado e testado em uma máquina limpa, independente do ambiente local.

## 8. EVIDÊNCIAS DE FUNCIONAMENTO DO SOFTWARE (1/2 e 2/2)

Suba a aplicação com `mvn spring-boot:run` e abra `http://localhost:8080`. São três capturas:

**Captura 1 — painel completo.** Mostra o panorama com os totais e a tabela de estoque ordenada por risco de perda, com os selos de situação.

*Legenda:* Painel principal do MVP. O saldo de cada alimento é derivado do histórico de doações e entregas, e a lista é ordenada pelo risco de perda, colocando no topo o que precisa sair primeiro.

**Captura 2 — recurso de acessibilidade (a mais importante).** Clique em **Ouvir resumo do estoque**. A faixa dourada "Lendo em voz alta" aparece no topo com a transcrição do que está sendo falado. Capture com essa faixa visível.

*Legenda:* Recurso de acessibilidade do MVP. O botão "Ouvir resumo do estoque" lê em voz alta, em português, os totais do dia — quantos alimentos há em estoque, quantos quilos e litros estão disponíveis, quantos itens vencem nos próximos sete dias e quantas entregas já foram feitas — e exibe a transcrição como alternativa equivalente para quem não tem áudio. Isso atende diretamente o público que opera um banco de alimentos comunitário: voluntários em sua maioria idosos, parte deles com baixa visão ou pouca familiaridade com leitura na tela, que hoje dependem de outra pessoa para interpretar a planilha. Ao tornar o número do estoque audível, o sistema permite que esse voluntário decida sozinho o que distribuir primeiro — e é assim que o recurso serve ao **ODS 2 (Fome Zero)**: menos alimento perdido por vencimento não percebido, e entrega mais rápida para as famílias atendidas.

**Captura 3 — regra de negócio em ação.** Registre uma entrega com quantidade acima do saldo. A mensagem "Saldo insuficiente de ..." aparece no formulário. Capture com a mensagem visível. (Alternativa: ativar o **Alto contraste** e capturar o painel inteiro em modo de alto contraste.)

*Legenda:* O sistema bloqueia entregas acima do saldo disponível e devolve a mensagem de negócio diretamente no formulário, impedindo que uma família seja encaminhada para receber uma cesta que já não existe.

## 9. PRIMEIRA RODADA DE VALIDAÇÃO — pendente

Preencher com data, participantes e feedbacks reais da primeira rodada de teste de usabilidade.

## 10. SEGUNDA RODADA DE VALIDAÇÃO — pendente

Preencher com data, participantes e feedbacks reais da segunda rodada.

## 11. APRIMORAMENTO ORIENTADO POR FEEDBACK — pendente

Descrever **uma** mudança técnica concreta implementada por causa de **um** feedback específico, citando o arquivo alterado e o commit correspondente.

## 12. REVISÃO DA EXPERIÊNCIA PRÁTICA

**Texto:**

A experiência partiu de um MVP planejado e terminou com ele rodando, versionado e testado. O percurso teve quatro movimentos. O primeiro foi traduzir o problema em domínio: entender que um banco de alimentos não controla "produtos", e sim lotes com validade, e que é a validade — não a quantidade — que determina a urgência. O segundo foi decidir a arquitetura do estoque: optei por derivar o saldo do histórico em vez de guardá-lo em um campo, aceitando um custo de processamento em troca de rastreabilidade total. O terceiro foi cobrir as regras com testes nos dois níveis, para que a recusa de um lote vencido continue valendo mesmo que a porta de entrada do sistema mude. O quarto foi automatizar a verificação com integração contínua, tirando do meu ambiente local a responsabilidade de dizer se o código funciona.

## 13. AUTOAVALIAÇÃO E REFLEXÃO

**Texto:**

O que mais mudou minha forma de trabalhar foi o *pull request* de auto-revisão. Revisar o próprio código com a obrigação de escrever o raciocínio me fez enxergar duas coisas que teriam passado batido: a varredura duplicada no método `resumo()`, que chama o cálculo de saldo duas vezes, e o console do H2 exposto sem autenticação — conveniente para demonstrar, inaceitável em uso real. Nenhuma das duas apareceu enquanto eu escrevia; apareceram quando eu li o que tinha escrito com a intenção de criticar.

A integração contínua teve um efeito parecido em outra escala. Com o pipeline rodando a cada push, "funciona na minha máquina" deixou de ser uma frase possível. O build em máquina limpa é um juiz externo, e isso muda a postura: o cuidado passa a ser antes do push, não depois do erro.

Onde preciso evoluir: a cobertura de testes concentra-se nas regras de negócio, que é onde o risco está, mas a camada web ainda depende dos testes de integração para ser exercitada — falta teste de contrato dos *endpoints*. E a decisão de derivar o saldo, que defendo, tem um limite de escala que eu ainda não medi; o passo honesto seria escrever um teste de carga em vez de confiar na estimativa de "algumas centenas de registros por ano".

Tecnicamente, o que levo desta etapa é menos sobre Spring e mais sobre engenharia: código sem histórico legível, sem teste e sem verificação automática não é entregável — é rascunho.
