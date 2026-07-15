# ADR 0002 — Portas como interfaces puras definidas pela aplicação

**Status:** aceito

## Contexto

Em projeto Spring é tentador fazer a "porta" de saída estender `JpaRepository`. Funciona, mas é uma armadilha: o Spring Data vaza para dentro da aplicação e a inversão de dependência passa a existir só no papel — na prática a aplicação fica casada com o framework de persistência.

## Decisão

As portas (`application.port.in` e `application.port.out`) são interfaces Java puras, escritas nos termos do domínio e definidas por quem as consome, não por quem as implementa. Quem se vira para atendê-las é a infraestrutura: os adapters traduzem domínio ↔ entidade JPA com mappers dedicados, e o `JpaRepository` fica escondido atrás do adapter, longe dos olhos das camadas internas.

## Consequências

`domain` e `application` compilam sem Spring nem JPA, o que me deixa testá-los com construtor e Mockito, sem subir contexto. E não confio só na disciplina para isso continuar verdade: um teste de arquitetura (`ArchitectureTest`, ArchUnit) quebra o build se alguém encostar framework nas camadas internas. O preço é mais classes por agregado — porta, adapter, mapper e entidade JPA —, que aceito como o custo natural de manter as fronteiras limpas.
