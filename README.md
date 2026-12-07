# Banco de Alimentos — MVP de controle de doações e estoque

[![CI](https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp/actions/workflows/ci.yml/badge.svg)](https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp/actions/workflows/ci.yml)

MVP desenvolvido na **Experiência Prática III — Projeto de Software** (Análise e Desenvolvimento de Sistemas, Universidade Cruzeiro do Sul).

## O problema

Bancos de alimentos comunitários recebem doações de supermercados, paróquias e campanhas, e repassam cestas para famílias e casas de apoio. O controle costuma ser feito em caderno ou planilha solta. Duas consequências aparecem sempre:

1. **Perda por vencimento** — ninguém enxerga quais lotes estão prestes a vencer, e comida boa é descartada.
2. **Estoque furado** — a equipe promete uma cesta que já não existe, e a família volta para casa sem nada.

## A solução

Um sistema web que registra cada entrada e cada saída, deriva o saldo do histórico completo (sem campo de "quantidade atual" editável à mão) e destaca o que precisa sair primeiro.

Regras que o sistema aplica sozinho:

- lote vencido não entra no estoque;
- entrega acima do saldo disponível é bloqueada;
- itens com validade em até 7 dias sobem para o topo da lista como **críticos**;
- quantidades precisam ser maiores que zero.

## ODS 2 — Fome Zero

O MVP atua em duas frentes do **Objetivo de Desenvolvimento Sustentável 2**: reduz a perda de alimentos já doados e encurta o tempo entre a doação e a entrega para quem precisa.

### Acessibilidade

O público que opera o sistema é majoritariamente voluntário — muitos idosos, alguns com baixa visão ou pouca familiaridade com texto na tela. O painel traz:

| Recurso | O que resolve |
|---|---|
| **Leitura por voz dos totais** (`Ouvir resumo do estoque`) | Voluntário com baixa visão ou baixa alfabetização ouve os números do dia em português, sem depender de leitor de tela instalado |
| Transcrição visível do que está sendo falado | Alternativa equivalente para quem não tem áudio disponível |
| Modo alto contraste | Leitura em galpões com iluminação ruim e para baixa visão |
| Fonte ampliada | Ajuste sem precisar do zoom do navegador |
| Navegação completa por teclado, `skip link` e foco visível | Operação sem mouse |
| Regiões `aria-live` | Todo retorno do servidor é anunciado para leitores de tela |

## Stack

- Java 21 · Spring Boot 3.3
- Spring Data JPA · H2 em memória
- Bean Validation
- JUnit 5 · Mockito · AssertJ · MockMvc
- JaCoCo
- GitHub Actions

## Como rodar

```bash
git clone https://github.com/joseeliasdeoliveiralopes-oss/banco-de-alimentos-mvp.git
cd banco-de-alimentos-mvp
mvn spring-boot:run
```

Abra <http://localhost:8080>. A aplicação sobe com uma carga de demonstração (5 alimentos, 3 doações e 2 entregas).

## Testes e cobertura

```bash
mvn verify
```

O relatório do JaCoCo fica em `target/site/jacoco/index.html`.

## API

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/alimentos` | Catálogo de alimentos |
| `POST` | `/api/alimentos` | Cadastra um alimento |
| `GET` | `/api/doacoes` | Doações recebidas |
| `POST` | `/api/doacoes` | Registra uma doação |
| `GET` | `/api/distribuicoes` | Entregas realizadas |
| `POST` | `/api/distribuicoes` | Registra uma entrega |
| `GET` | `/api/estoque` | Saldo por alimento |
| `GET` | `/api/estoque/alertas` | Itens vencidos ou vencendo em 7 dias |
| `GET` | `/api/estoque/resumo` | Totais do painel e da leitura por voz |

## Arquitetura

```
web/          controllers REST, DTOs e tratamento de erro
service/      regras de negócio e cálculo de saldo
repository/   Spring Data JPA
domain/       entidades e exceção de negócio
resources/static/  painel acessível (HTML, CSS, JS sem framework)
```

O saldo **não é persistido**: `EstoqueService` o deriva das doações e distribuições a cada consulta. Isso mantém a auditoria completa de onde cada quilo entrou e saiu, e elimina a classe de bug em que o campo de saldo e o histórico divergem.

## Licença

Projeto acadêmico, uso livre para fins educacionais.
