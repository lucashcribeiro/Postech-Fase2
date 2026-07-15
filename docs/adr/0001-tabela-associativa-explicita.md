# ADR 0001 — Tabela associativa explícita em vez de `@ManyToMany`

**Status:** aceito

## Contexto

Um usuário pode acumular vários tipos ao mesmo tempo: Cliente, Dono de Restaurante e quaisquer outros que sejam criados pela API. O caminho fácil no JPA seria um `@ManyToMany`, que cria e cuida da tabela de junção sozinho — e, de quebra, a esconde do código.

## Decisão

Preferi mapear `usuario_tipo_usuario` como uma entidade de verdade (`UsuarioTipoUsuarioJpaEntity`), com chave primária composta `(usuario_id, tipo_usuario_id)`. A associação vira um objeto de primeira classe, não um detalhe implícito do ORM.

A razão principal é não me pintar num canto: se um dia a associação precisar de um campo próprio (a data em que o tipo foi concedido, por exemplo), já tenho onde colocar, sem migração destrutiva. E a PK composta resolve a unicidade do par no próprio banco, então não preciso checar duplicata na mão.

## Consequências

A conta a pagar é a sincronização manual dos tipos no adapter (`sincronizarTipos`), mais verbosa do que deixar o `@ManyToMany` resolver. Criar um usuário também custa alguns round-trips: salvo para obter o id que a PK composta exige, sincronizo os tipos, salvo de novo e re-busco com `join fetch` para devolver o agregado completo. Aceitei esse custo em troca da simplicidade — e ele é seguro, porque tudo roda dentro da transação única do caso de uso (ver ADR 0003).
