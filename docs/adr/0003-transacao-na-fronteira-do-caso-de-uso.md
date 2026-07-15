# ADR 0003 — Transação demarcada na fronteira do caso de uso

**Status:** aceito (troca o desenho anterior, que punha `@Transactional` nos adapters de persistência)

## Contexto

No primeiro desenho o `@Transactional` morava nos adapters: cada chamada de porta de saída abria a própria transação. O problema aparece num caso de uso multi-passo — `UsuarioService.excluir`, por exemplo, checa se existe, checa se tem restaurantes e só então deleta —, que acabava rodando em várias transações independentes. As constraints do banco mascaravam as corridas, mas bastava o primeiro caso de uso com duas escritas para ele ficar silenciosamente não-atômico. Não quis deixar essa bomba armada.

## Decisão

Movi a fronteira transacional para onde ela pertence: o caso de uso. O `TransactionalUseCaseDecorator` (um proxy dinâmico em `infrastructure.config`) envolve cada porta de entrada num `TransactionTemplate.execute` na hora em que os beans nascem, no `ApplicationConfig`. Os adapters não abrem transação nenhuma, e uma regra do `ArchitectureTest` garante que ninguém volte a pôr `@Transactional` lá.

## Consequências

Cada invocação de caso de uso vira exatamente uma transação, então os fluxos multi-passo passam a ser atômicos por construção. A camada de aplicação continua sem Spring: a demarcação vive na infraestrutura, junto do wiring, que já era o lugar dela. As consultas ganham `@SomenteLeitura` — uma anotação minha, sem dependência de framework — e rodam em transação `readOnly`, preservando a otimização de leitura que os adapters tinham antes. Para o wiring não se perder no caminho, o `ApplicationConfigTest` falha se alguém tirar o decorator dos beans.
