Primeira entrega funcional do MVP planejado nas experiências anteriores.

**O que entra neste PR**

- Modelo de domínio: alimentos, doações com itens e validade por lote, distribuições.
- `EstoqueService`, que deriva o saldo do histórico de movimentações e classifica o risco de perda por faixa de validade.
- API REST para catálogo, doações, entregas, saldo, alertas e resumo.
- Painel web acessível, com leitura por voz dos totais, alto contraste, fonte ampliada e navegação por teclado.
- 25 testes — unitários com Mockito e de integração com MockMvc sobre H2.
- Pipeline de CI no GitHub Actions com build, testes e relatório de cobertura JaCoCo.

**Regras de negócio aplicadas**

| Regra | Onde |
|---|---|
| Lote vencido não entra no estoque | `DoacaoService#validarValidade` |
| Entrega acima do saldo é bloqueada | `DistribuicaoService#registrar` |
| Quantidade precisa ser maior que zero | `DoacaoService`, `DistribuicaoService` |
| Validade em até 7 dias vira alerta crítico | `EstoqueService.Acumulador#situacao` |

**Fora de escopo nesta entrega:** autenticação, perfis de usuário e persistência em banco externo.
