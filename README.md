# Gestão de Restaurantes API — Tech Challenge Fase 2

[![CI](https://github.com/lucashcribeiro/Postech-Fase2/actions/workflows/ci.yml/badge.svg)](https://github.com/lucashcribeiro/Postech-Fase2/actions/workflows/ci.yml)

API REST de gestão compartilhada de restaurantes (FIAP POSTECH — Arquitetura de Software em Java).

## Visão geral

Monólito organizado em camadas seguindo **Clean Architecture** (Domain, Application, Infrastructure), com **Spring Boot 3.5**, **Java 21** e **PostgreSQL**. As dependências apontam sempre para dentro (a **Regra da Dependência**): a camada mais interna, `domain`, não conhece nenhuma das externas.

Escopo da Fase 2:

- CRUD de tipo de usuário
- Associação N:N de tipos a usuários (`usuario_tipo_usuario`)
- CRUD de restaurante (com dono = usuário existente)
- CRUD de itens de cardápio
- CRUD de usuário (nome, email e senha)
- **Autenticação JWT + autorização por papel (RBAC)** reaproveitando `TipoUsuario`

**Fora de escopo:** pedidos, avaliações, pagamento, frontend, upload real de fotos, refresh token e recuperação de senha.

## Arquitetura

```text
br.com.fiap.restaurantes
├── domain          → modelos, Value Objects (Email), regras e DomainException (sem Spring/JPA)
├── application     → casos de uso, portas in/out e exceções de aplicação (not-found, conflito, credenciais)
└── infrastructure
    ├── config      → @Bean ligando portas ↔ adapters + transação na fronteira do caso de uso
    ├── security    → Spring Security, filtro JWT, adapters de BCrypt/token (portas out)
    ├── web         → controllers, DTOs, erros HTTP
    └── persistence → entidades JPA, Spring Data, adapters
```

Fluxo de dependências: `infrastructure` → `application` → `domain` — a **Regra da Dependência** da Clean Architecture, garantida por teste de arquitetura ([`ArchitectureTest`](src/test/java/br/com/fiap/restaurantes/ArchitectureTest.java), ArchUnit): nenhuma classe de `domain` importa Spring/JPA nem a camada de aplicação; nenhuma classe de `application` importa Spring/JPA nem a infraestrutura. A "modularidade" aqui é essa fronteira de dependência imposta por teste, não módulos Maven separados.

As **exceções seguem a camada que as origina**: violações de regra de domínio (`DomainException`) vivem em `domain`; falhas de caso de uso — recurso inexistente (`ResourceNotFoundException`) e conflito de negócio (`BusinessConflictException`) — vivem em `application.exception`. A tradução para status HTTP (400/404/409) fica isolada no `GlobalExceptionHandler` da camada web.

Cada caso de uso executa em **uma única transação**, demarcada na porta de entrada pelo [`TransactionalUseCaseDecorator`](src/main/java/br/com/fiap/restaurantes/infrastructure/config/TransactionalUseCaseDecorator.java) — os serviços de aplicação seguem POJOs sem Spring.

### Diagrama de contêiner

```mermaid
flowchart LR
    cliente["Cliente HTTP<br/>(Bruno / Postman / Swagger UI)"] -->|REST + JSON| api

    subgraph api["gestao-restaurantes-api — Spring Boot 3.5 / Java 21"]
        web["infrastructure.web<br/>controllers + DTOs"] --> uc["application<br/>casos de uso (POJO)<br/>transação por caso de uso"]
        uc --> dom["domain<br/>modelos + regras"]
        uc -->|portas out| pers["infrastructure.persistence<br/>adapters + JPA"]
        pers --> dom
    end

    pers -->|JDBC| db[("PostgreSQL 16")]
    flyway["Flyway<br/>(migrações V1..V4)"] --> db
```

### Decisões arquiteturais (ADRs)

- [ADR 0001 — Tabela associativa explícita em vez de `@ManyToMany`](docs/adr/0001-tabela-associativa-explicita.md)
- [ADR 0002 — Portas como interfaces puras definidas pela aplicação](docs/adr/0002-portas-como-interfaces-puras.md)
- [ADR 0003 — Transação demarcada na fronteira do caso de uso](docs/adr/0003-transacao-na-fronteira-do-caso-de-uso.md)
- [ADR 0004 — Listagens sem paginação](docs/adr/0004-listagens-sem-paginacao.md)
- [ADR 0005 — Autenticação JWT stateless com autorização por papel (RBAC)](docs/adr/0005-autenticacao-jwt-rbac.md)

**Decisão central:** um usuário é cadastrado uma única vez e pode ter **vários tipos ao mesmo tempo** via tabela associativa `usuario_tipo_usuario`.

No código Java, essa tabela é a entidade [`UsuarioTipoUsuarioJpaEntity`](src/main/java/br/com/fiap/restaurantes/infrastructure/persistence/entity/UsuarioTipoUsuarioJpaEntity.java) (não um `@ManyToMany` implícito). Assim fica fácil acrescentar campos depois (ex.: data da associação).

Os tipos **não são fixos em dois**. `Cliente` e `Dono de Restaurante` entram só como seed de demonstração (`V2`). Você pode criar quantos tipos quiser com `POST /tipos-usuario` e vincular cada um a qualquer usuário com `PUT /usuarios/{usuarioId}/tipos-usuario/{tipoId}` — a associação é **idempotente** (repetir o mesmo `PUT` retorna `204` sem efeito colateral) e a PK composta `(usuario_id, tipo_usuario_id)` impede duplicar o mesmo par, permitindo N tipos por usuário.

## Modelo de dados

| Tabela | Papel |
|--------|--------|
| `usuario` | Pessoa (nome, email único) |
| `tipo_usuario` | Classificação de negócio (ex.: Cliente, Dono de Restaurante) |
| `usuario_tipo_usuario` | Associação N:N (entidade JPA `UsuarioTipoUsuarioJpaEntity`) |
| `restaurante` | Estabelecimento com `dono_usuario_id` |
| `item_cardapio` | Item vinculado a um restaurante (`preco NUMERIC`, `BigDecimal`) |

Schema criado por **Flyway**; Hibernate usa `ddl-auto=validate`.

## Stack

| Tecnologia | Versão / uso |
|------------|----------------|
| Java | 21 |
| Spring Boot | 3.5.16 |
| Spring Security + JWT (jjwt) | autenticação stateless + RBAC |
| PostgreSQL | 16 |
| Flyway | migrações SQL |
| JUnit / Mockito | testes unitários |
| Testcontainers | integração com PostgreSQL real |
| JaCoCo | cobertura mínima 80% |
| springdoc-openapi | Swagger UI (documentação interativa) |
| Docker Compose | app + banco |

## Como executar

### Pré-requisitos

- Docker 20.10+ com Compose v2 (comando `docker compose`) **ou**
- Java 21 + Maven + PostgreSQL local

### Docker Compose (recomendado)

```bash
docker compose up --build
```

API: `http://localhost:8080`

> O primeiro build baixa as dependências Maven dentro da imagem e pode levar alguns minutos; as execuções seguintes usam cache. As portas `8080` (API) e `5432` (PostgreSQL) precisam estar livres.

Encerrar e limpar volumes:

```bash
docker compose down -v
```

### Local

1. Suba o PostgreSQL (ou só o serviço `db` do Compose).
2. Configure variáveis (veja `.env.example`):

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/gestao_restaurantes
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres
export JWT_SECRET=troque-este-segredo-em-producao-com-no-minimo-32-bytes
```

3. Execute:

```bash
./mvnw spring-boot:run
```

## Autenticação e autorização

A API usa **JWT stateless**. O fluxo é: cadastrar (`POST /usuarios`, público) → autenticar (`POST /auth/login`) → enviar o token em `Authorization: Bearer <token>` nas demais chamadas. As senhas são guardadas com **BCrypt**.

Os papéis vêm dos `TipoUsuario` do usuário (RBAC). Como o token carrega os papéis do momento do login, **ao ganhar um novo tipo é preciso autenticar de novo** para o token refletir a mudança.

| Acesso exigido | Endpoints |
|----------------|-----------|
| **Público** | `POST /auth/login`, `POST /usuarios` (cadastro), `/actuator/health`, Swagger UI, `/v3/api-docs` |
| **Autenticado** (qualquer papel) | todos os GET, CRUD de tipos de usuário, associações usuário↔tipo |
| **`Dono de Restaurante`** | `POST`/`PUT`/`DELETE` de `/restaurantes/**` e de itens de cardápio |

> Para virar `Dono de Restaurante` na demo: cadastre-se, faça login, associe o tipo `Dono de Restaurante` a si (basta estar autenticado) e faça login de novo — o novo token trará o papel. Associar papéis exige apenas autenticação (e não a autoridade de dono) de propósito, para não criar deadlock de bootstrap; num sistema real isso seria uma ação administrativa. Ver [ADR 0005](docs/adr/0005-autenticacao-jwt-rbac.md).

## Endpoints

Documentação interativa (Swagger UI): `http://localhost:8080/swagger-ui.html`
Especificação OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

### Autenticação

| Método | Endpoint | Sucesso | Acesso |
|--------|----------|---------|--------|
| POST | `/auth/login` | 200 | público |

### Usuários

| Método | Endpoint | Sucesso | Acesso |
|--------|----------|---------|--------|
| POST | `/usuarios` | 201 | público (cadastro) |
| GET | `/usuarios` | 200 | autenticado |
| GET | `/usuarios/{id}` | 200 | autenticado |
| PUT | `/usuarios/{id}` | 200 | autenticado |
| DELETE | `/usuarios/{id}` | 204 | autenticado |

### Tipos de usuário e associação

| Método | Endpoint | Sucesso |
|--------|----------|---------|
| POST | `/tipos-usuario` | 201 |
| GET | `/tipos-usuario` | 200 |
| GET | `/tipos-usuario/{id}` | 200 |
| PUT | `/tipos-usuario/{id}` | 200 |
| DELETE | `/tipos-usuario/{id}` | 204 |
| PUT | `/usuarios/{usuarioId}/tipos-usuario/{tipoId}` | 204 |
| DELETE | `/usuarios/{usuarioId}/tipos-usuario/{tipoId}` | 204 |
| GET | `/usuarios/{usuarioId}/tipos-usuario` | 200 |

### Restaurantes

| Método | Endpoint | Sucesso |
|--------|----------|---------|
| POST | `/restaurantes` | 201 |
| GET | `/restaurantes` | 200 |
| GET | `/restaurantes/{id}` | 200 |
| PUT | `/restaurantes/{id}` | 200 |
| DELETE | `/restaurantes/{id}` | 204 |

### Itens de cardápio

| Método | Endpoint | Sucesso |
|--------|----------|---------|
| POST | `/restaurantes/{restauranteId}/itens-cardapio` | 201 |
| GET | `/restaurantes/{restauranteId}/itens-cardapio` | 200 |
| GET | `/itens-cardapio/{id}` | 200 |
| PUT | `/itens-cardapio/{id}` | 200 |
| DELETE | `/itens-cardapio/{id}` | 204 |

### Exemplos JSON (corpo dos endpoints — exceto GET)

GETs e DELETEs não exigem body. Associações (`PUT`/`DELETE` de tipos no usuário) também usam só path params (`{}` opcional).

**POST `/usuarios`** (público — cadastro):

```json
{ "nome": "Lucas Ribeiro", "email": "lucas@email.com", "senha": "senha123" }
```

**POST `/auth/login`** (público) → resposta `{ "token": "...", "tipo": "Bearer" }`:

```json
{ "email": "lucas@email.com", "senha": "senha123" }
```

**PUT `/usuarios/{id}`** (autenticado — sem senha):

```json
{ "nome": "Lucas Ribeiro Atualizado", "email": "lucas@email.com" }
```

**POST `/tipos-usuario`** / **PUT `/tipos-usuario/{id}`**:

```json
{ "nome": "Gerente" }
```

**PUT `/usuarios/{usuarioId}/tipos-usuario/{tipoId}`** — vincula usuário ↔ tipo (N:N); path define o vínculo:

```json
{}
```

Ex.: `PUT /usuarios/1/tipos-usuario/2` associa o usuário `1` ao tipo `Dono de Restaurante`. Confira com `GET /usuarios/1/tipos-usuario`.

**POST `/restaurantes`** / **PUT `/restaurantes/{id}`** — vincula usuário ↔ restaurante como **dono** pelo campo `donoUsuarioId` (exige papel `Dono de Restaurante` no token):

```json
{
  "nome": "Cantina da Praça",
  "endereco": "Rua das Flores, 100",
  "tipoCozinha": "Italiana",
  "horarioFuncionamento": "Seg a Sáb, 11h às 23h",
  "donoUsuarioId": 1
}
```

Ordem típica: associar tipo `Dono de Restaurante` → login de novo → `POST /restaurantes` com `donoUsuarioId` = id do usuário.

**POST `/restaurantes/{restauranteId}/itens-cardapio`** / **PUT `/itens-cardapio/{id}`**:

```json
{
  "nome": "Lasanha à Bolonhesa",
  "descricao": "Lasanha artesanal com molho bolonhesa",
  "preco": 49.90,
  "apenasConsumoLocal": false,
  "caminhoFoto": "/imagens/lasanha-bolonhesa.jpg"
}
```

### Erros

Corpo estruturado com `status`, `titulo`, `detalhe`, `caminho`, `horario`:

- **400** validação / regra de domínio
- **401** não autenticado (sem token, token inválido/expirado ou credenciais erradas no login)
- **403** autenticado, mas sem o papel exigido (ex.: `Cliente` tentando criar restaurante)
- **404** recurso inexistente
- **409** conflito (email duplicado, exclusão com referências)
- **500** erro inesperado (sem stack trace ao cliente)

## Como testar

```bash
./mvnw clean verify
```

Relatório JaCoCo: `target/site/jacoco/index.html` (mínimo 80%, verificado no build).

> Os **testes de integração** ([`GestaoRestaurantesIntegrationTest`](src/test/java/br/com/fiap/restaurantes/GestaoRestaurantesIntegrationTest.java)) sobem um PostgreSQL real via Testcontainers e **exigem Docker em execução**. Sem Docker, são pulados com aviso e apenas os testes unitários e de arquitetura rodam. No CI (GitHub Actions) eles executam sempre.

Há **duas collections equivalentes** (mesmos endpoints e fluxo):

| Cliente | Onde | Como abrir |
|---------|------|------------|
| **Bruno** | pasta [`bruno/`](bruno/) | *Open Collection* → selecione a pasta; ambiente **Local**. Scripts: `bru.setVar` |
| **Postman** | [`postman/Gestao-Restaurantes-Fase-2.postman_collection.json`](postman/Gestao-Restaurantes-Fase-2.postman_collection.json) | *Import* → arquivo JSON. Scripts: `pm.*` |

Não misture: collection Postman importada no Bruno quebra (`pm is not defined`). Use cada uma no cliente correspondente.

Ambas cobrem CRUDs, associação usuário↔tipo, vínculo usuário↔restaurante (`donoUsuarioId`), cenários de erro e limpeza (DELETEs). `baseUrl` padrão: `http://localhost:8080`.

## Decisões e limitações

- `horario_funcionamento` é texto livre (sem cálculo aberto/fechado).
- `caminho_foto` é string obrigatória; não há upload de arquivo.
- Itens de cardápio pertencem a um restaurante: a listagem é sempre por restaurante (`GET /restaurantes/{id}/itens-cardapio`); não há listagem global de itens nem transferência de item entre restaurantes.
- `TipoUsuario` é ao mesmo tempo classificação de negócio e **papel de autorização** (RBAC): os nomes dos tipos viram *authorities* no token JWT. Ver [ADR 0005](docs/adr/0005-autenticacao-jwt-rbac.md).
- Regra mínima do dono: usuário existente (FK + validação no caso de uso).
- **Segredo do JWT** vem de `JWT_SECRET` (com default só para desenvolvimento); em produção deve ser sobrescrito por variável de ambiente. Não há refresh token nem revogação (stateless): o token vale até expirar (`JWT_EXPIRATION_MS`, padrão 1h).
- Remover um tipo não associado ao usuário (`DELETE /usuarios/{id}/tipos-usuario/{tipoId}`) é tratado como violação de regra de domínio (`400`), enquanto associar um tipo já associado é idempotente (`204`).
- **Sem paginação:** `GET /usuarios` e `GET /restaurantes` retornam todos os registros — aceitável no volume da demo. Paginar exigiria rever o `join fetch` de coleção em `findAllWithTipos` (não pagina em SQL). Ver [ADR 0004](docs/adr/0004-listagens-sem-paginacao.md).

## Materiais de entrega

- Código-fonte neste repositório
- Docker Compose (`docker compose up --build`)
- Collections Bruno (`bruno/`) e Postman (`postman/…`) — equivalentes
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Vídeo (~5 min): *link a publicar*
