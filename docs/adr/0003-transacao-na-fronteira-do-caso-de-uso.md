# ADR 0003 — Transação demarcada na fronteira do caso de uso

**Status:** aceito (substitui o desenho anterior, com `@Transactional` nos adapters de persistência)

## Contexto

No desenho original, `@Transactional` ficava nas classes de adapter: cada chamada de porta de saída abria a própria transação, e um caso de uso multi-passo (ex.: `UsuarioService.excluir` = existe? → tem restaurantes? → deleta) rodava em N transações. As constraints do banco mitigavam as corridas, mas o primeiro caso de uso com duas escritas seria silenciosamente não-atômico.

## Decisão

A fronteira transacional é o caso de uso. O `TransactionalUseCaseDecorator` (proxy dinâmico em `infrastructure.config`) envolve cada porta de entrada em `TransactionTemplate.execute` no momento em que os beans são criados no `ApplicationConfig`. Os adapters de persistência não demarcam transação nenhuma — regra travada no `ArchitectureTest`.

## Consequências

- Cada invocação de caso de uso executa em exatamente uma transação; casos de uso multi-passo são atômicos por construção.
- A camada de aplicação continua sem Spring: a demarcação vive na infraestrutura, onde o wiring já acontecia.
- Métodos de consulta são marcados com `@SomenteLeitura` (anotação própria da aplicação, sem dependência de framework) e executam em transação `readOnly = true`, preservando a otimização de leitura que existia nos adapters.
- O wiring é protegido por teste (`ApplicationConfigTest`): remover o decorator dos beans quebra a suíte.
