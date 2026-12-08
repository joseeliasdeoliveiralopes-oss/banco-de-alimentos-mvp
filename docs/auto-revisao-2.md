## Auto-revisão 2 — qualidade e segurança

**Arquivos:** `src/main/java/br/com/bancoalimentos/web/`, `src/main/resources/application.yml`

A validação está deliberadamente em duas camadas. O Bean Validation nos records de request (`@NotBlank`, `@NotEmpty`, `@NotNull`) protege o formato do payload; as regras de negócio ficam nos services, não nos controllers. Isso significa que a regra "lote vencido não entra" continua valendo mesmo que amanhã a entrada seja um importador de planilha ou uma fila de mensagens, e não o controller. O `ApiExceptionHandler` concentra a tradução para HTTP, então nenhuma stack trace vaza para o cliente.

Dois pontos que **precisam ser tratados antes de qualquer uso real**, e que registro aqui para não passarem despercebidos:

1. **Console do H2 exposto.** `spring.h2.console.enabled=true` publica `/h2-console` sem autenticação. É conveniente para demonstrar o MVP, mas é acesso irrestrito ao banco. Precisa ser desligado ou restrito ao perfil de desenvolvimento antes de ir a campo.
2. **API sem autenticação.** Qualquer requisição pode registrar doação ou entrega. Para o MVP em ambiente controlado isso é aceitável; para uso real, entra Spring Security com perfis separados para quem recebe doação e quem entrega cesta.

Nenhum dos dois é bug do código entregue — são limites conscientes do escopo do MVP, e ficam como as primeiras tarefas da próxima etapa.
