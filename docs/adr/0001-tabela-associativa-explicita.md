# ADR 0001 — Tabela associativa explícita em vez de `@ManyToMany`

**Status:** aceito

## Contexto

Um usuário pode ter vários tipos ao mesmo tempo (Cliente, Dono de Restaurante, outros criados via API). O JPA oferece `@ManyToMany` implícito, que esconde a tabela de junção.

## Decisão

Mapear `usuario_tipo_usuario` como entidade própria (`UsuarioTipoUsuarioJpaEntity`) com PK composta `(usuario_id, tipo_usuario_id)`.

## Consequências

- A PK composta impede duplicar o mesmo par usuário/tipo no banco, sem regra extra.
- Fica trivial acrescentar campos à associação depois (ex.: data da associação) sem migração destrutiva.
- Custo: a sincronização dos tipos no adapter é manual (`sincronizarTipos`), mais verbosa que o `@ManyToMany`.
- Custo: criar usuário faz múltiplos round-trips (save para obter o id exigido pela PK composta, sincronização dos tipos, novo save e re-busca com `join fetch` para devolver o agregado completo) — aceito pela simplicidade, e atômico porque tudo roda na transação única do caso de uso (ver ADR 0003).
