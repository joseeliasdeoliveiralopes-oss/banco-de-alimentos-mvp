# Pull Request — auto-revisão técnica

> Conteúdo usado na abertura do PR `feat/controle-de-doacoes-e-estoque` → `main`
> e nos comentários de auto-revisão exigidos pela Etapa 2 da Experiência Prática III.

---

## Título

`feat: MVP de controle de doações e estoque do banco de alimentos`

## Descrição

Primeira entrega funcional do MVP planejado nas experiências anteriores.

**O que entra neste PR**

- Modelo de domínio: alimentos, doações com itens e validade por lote, distribuições.
- `EstoqueService`, que deriva o saldo do histórico de movimentações e classifica o risco de perda por faixa de validade.
- API REST para catálogo, doações, entregas, saldo, alertas e resumo.
- Painel web acessível, com leitura por voz dos totais, alto contraste, fonte ampliada e navegação por teclado.
- 18 testes — unitários com Mockito e de integração com MockMvc sobre H2.
- Pipeline de CI no GitHub Actions com build, testes e relatório de cobertura JaCoCo.

**Regras de negócio aplicadas**

| Regra | Onde |
|---|---|
| Lote vencido não entra no estoque | `DoacaoService#validarValidade` |
| Entrega acima do saldo é bloqueada | `DistribuicaoService#registrar` |
| Quantidade precisa ser maior que zero | `DoacaoService`, `DistribuicaoService` |
| Validade em até 7 dias vira alerta crítico | `EstoqueService.Acumulador#situacao` |

**Fora de escopo nesta entrega:** autenticação, perfis de usuário e persistência em banco externo.

---

## Comentário de auto-revisão 1 — refatoração e arquitetura

**Arquivo:** `src/main/java/br/com/bancoalimentos/service/EstoqueService.java`

Revisando o próprio código, a decisão mais pesada deste PR é não persistir o saldo. `saldosEm` recalcula tudo a cada chamada, percorrendo `doacaoRepository.findAll()` e `distribuicaoRepository.findAll()`.

Mantive assim de propósito. Um campo `quantidadeAtual` editável abre a classe de bug mais comum nesse tipo de sistema: o saldo e o histórico divergem, e ninguém consegue dizer qual dos dois está certo. Derivando o saldo, qualquer número da tela é rastreável até a doação ou a entrega que o produziu — o que é exatamente o que uma ONG precisa para prestar contas a quem doou.

O custo é claro e aceito: a complexidade é O(movimentações), e isso só se sustenta na escala de um banco de alimentos de bairro — algumas centenas de registros por ano. O ponto de refatoração está identificado: quando o volume crescer, a saída não é voltar ao campo mutável, e sim materializar o saldo numa projeção atualizada por evento, mantendo o histórico como fonte da verdade.

Uma mudança menor que já vale: `resumo()` chama `saldos()` e depois `alertas()`, que chama `saldos()` de novo — duas varreduras onde uma bastaria. Está isolado em um método privado, então é refatoração de baixo risco para a próxima iteração.

## Comentário de auto-revisão 2 — qualidade e segurança

**Arquivos:** `src/main/java/br/com/bancoalimentos/web/`, `src/main/resources/application.yml`

A validação está deliberadamente em duas camadas. O Bean Validation nos records de request (`@NotBlank`, `@NotEmpty`, `@NotNull`) protege o formato do payload; as regras de negócio ficam nos services, não nos controllers. Isso significa que a regra "lote vencido não entra" continua valendo mesmo que amanhã a entrada seja um importador de planilha ou uma fila de mensagens, e não o controller. O `ApiExceptionHandler` concentra a tradução para HTTP, então nenhuma stack trace vaza para o cliente.

Dois pontos que **precisam ser tratados antes de qualquer uso real**, e que registro aqui para não passarem despercebidos:

1. **Console do H2 exposto.** `spring.h2.console.enabled=true` publica `/h2-console` sem autenticação. É conveniente para demonstrar o MVP, mas é acesso irrestrito ao banco. Precisa ser desligado ou restrito ao perfil de desenvolvimento antes de ir a campo.
2. **API sem autenticação.** Qualquer requisição pode registrar doação ou entrega. Para o MVP em ambiente controlado isso é aceitável; para uso real, entra Spring Security com perfis separados para quem recebe doação e quem entrega cesta.

Nenhum dos dois é bug do código entregue — são limites conscientes do escopo do MVP, e ficam como as primeiras tarefas da próxima etapa.
