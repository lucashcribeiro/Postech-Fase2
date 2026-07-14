# ADR 0002 — Portas como interfaces puras definidas pela aplicação

**Status:** aceito

## Contexto

O atalho comum em projetos Spring é a "porta" de saída estender `JpaRepository`, o que vaza Spring Data para a camada de aplicação e inverte a direção de dependência só no papel.

## Decisão

As portas (`application.port.in` e `application.port.out`) são interfaces Java puras, definidas pela aplicação e expressas em termos do domínio. A infraestrutura as implementa: adapters traduzem domínio ↔ entidade JPA via mappers dedicados, e o `JpaRepository` fica escondido atrás do adapter.

## Consequências

- `domain` e `application` compilam sem Spring/JPA — testáveis com construtor + Mockito, sem contexto Spring.
- A regra é travada por teste de arquitetura (`ArchitectureTest`, ArchUnit), não só por disciplina.
- Custo: mais classes (porta + adapter + mapper + entidade JPA por agregado).
