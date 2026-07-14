# ADR 0004 — Listagens sem paginação

**Status:** aceito (limitação consciente do escopo da Fase 2)

## Contexto

`GET /usuarios` e `GET /restaurantes` retornam todos os registros. Além disso, `findAllWithTipos` usa `join fetch` de coleção, que o Hibernate não consegue paginar em SQL (paginaria em memória).

## Decisão

Não paginar nesta fase. O volume de dados da demo (dezenas de registros) não justifica o custo de mudar o contrato das portas e o formato de resposta da API.

## Consequências

- Contrato simples: as listagens devolvem arrays JSON diretos.
- Para paginar no futuro: introduzir parâmetros página/tamanho nas portas de entrada e trocar o `join fetch` por busca em duas etapas (ids paginados + fetch dos tipos).
