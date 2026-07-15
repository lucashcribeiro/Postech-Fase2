# ADR 0004 — Listagens sem paginação

**Status:** aceito (limitação consciente do escopo da Fase 2)

## Contexto

`GET /usuarios` e `GET /restaurantes` devolvem todos os registros de uma vez. Some a isso o fato de `findAllWithTipos` usar `join fetch` de coleção, que o Hibernate não sabe paginar em SQL — ele até pagina, mas em memória, o que não resolve nada.

## Decisão

Não vou paginar nesta fase. O volume da demo é de dezenas de registros, e paginar de verdade custaria mudar o contrato das portas de entrada e o formato de resposta da API — esforço que não se paga no escopo atual.

## Consequências

O contrato fica simples: as listagens são arrays JSON diretos. Quando o volume justificar, o caminho já está claro — adicionar página e tamanho nas portas de entrada e trocar o `join fetch` por uma busca em duas etapas: primeiro os ids paginados, depois o fetch dos tipos.
