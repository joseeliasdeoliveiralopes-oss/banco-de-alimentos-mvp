## Auto-revisão 1 — refatoração e arquitetura

**Arquivo:** `src/main/java/br/com/bancoalimentos/service/EstoqueService.java`

Revisando o próprio código, a decisão mais pesada deste PR é não persistir o saldo. `saldosEm` recalcula tudo a cada chamada, percorrendo `doacaoRepository.findAll()` e `distribuicaoRepository.findAll()`.

Mantive assim de propósito. Um campo `quantidadeAtual` editável abre a classe de bug mais comum nesse tipo de sistema: o saldo e o histórico divergem, e ninguém consegue dizer qual dos dois está certo. Derivando o saldo, qualquer número da tela é rastreável até a doação ou a entrega que o produziu — o que é exatamente o que uma ONG precisa para prestar contas a quem doou.

O custo é claro e aceito: a complexidade é O(movimentações), e isso só se sustenta na escala de um banco de alimentos de bairro — algumas centenas de registros por ano. O ponto de refatoração está identificado: quando o volume crescer, a saída não é voltar ao campo mutável, e sim materializar o saldo numa projeção atualizada por evento, mantendo o histórico como fonte da verdade.

Uma mudança menor que já vale: `resumo()` chama `saldos()` e depois `alertas()`, que chama `saldos()` de novo — duas varreduras onde uma bastaria. Está isolado em um método privado, então é refatoração de baixo risco para a próxima iteração.
