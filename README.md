# Gestão de Restaurantes API — Tech Challenge Fase 2

API REST de gestão compartilhada de restaurantes (FIAP POSTECH — Arquitetura de Software em Java).

## Visão geral

Sistema monolítico modular com **Clean Architecture**, **Spring Boot 3.5**, **Java 21** e **PostgreSQL**.

Escopo da Fase 2:

- CRUD de tipo de usuário
- Associação N:N de tipos a usuários (`usuario_tipo_usuario`)
- CRUD de restaurante (com dono = usuário existente)
- CRUD de itens de cardápio
- CRUD mínimo de usuário (pré-requisito técnico: nome + email)

**Fora de escopo:** autenticação/Spring Security, pedidos, avaliações, pagamento, frontend, upload real de fotos.

## Arquitetura

```
br.com.fiap.restaurantes
├── domain          → modelos e regras (sem Spring/JPA)
├── application     → casos de uso + portas in/out
└── infrastructure
    ├── config      → @Bean ligando portas ↔ adapters
    ├── web         → controllers, DTOs, erros HTTP
    └── persistence → entidades JPA, Spring Data, adapters
```

Fluxo de dependências: `infrastructure` → `application` → `domain`.

**Decisão central:** um usuário é cadastrado uma única vez e pode ter **vários tipos ao mesmo tempo** via tabela associativa `usuario_tipo_usuario`.

No código Java, essa tabela é a entidade [`UsuarioTipoUsuarioJpaEntity`](src/main/java/br/com/fiap/restaurantes/infrastructure/persistence/entity/UsuarioTipoUsuarioJpaEntity.java) (não um `@ManyToMany` implícito). Assim fica fácil acrescentar campos depois (ex.: data da associação).

Os tipos **não são fixos em dois**. `Cliente` e `Dono de Restaurante` entram só como seed de demonstração (`V2`). Você pode criar quantos tipos quiser com `POST /tipos-usuario` e vincular cada um a qualquer usuário com `PUT /usuarios/{usuarioId}/tipos-usuario/{tipoId}` — a PK composta `(usuario_id, tipo_usuario_id)` impede duplicar o mesmo par, mas permite N tipos por usuário.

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
| PostgreSQL | 16 |
| Flyway | migrações SQL |
| JUnit / Mockito | testes unitários |
| Testcontainers | integração com PostgreSQL real |
| JaCoCo | cobertura mínima 80% |
| springdoc-openapi | Swagger UI (documentação interativa) |
| Docker Compose | app + banco |

## Como executar

### Pré-requisitos

- Docker e Docker Compose **ou**
- Java 21 + Maven + PostgreSQL local

### Docker Compose (recomendado)

```bash
docker compose up --build
```

API: `http://localhost:8080`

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
```

3. Execute:

```bash
./mvnw spring-boot:run
```

## Endpoints

Documentação interativa (Swagger UI): `http://localhost:8080/swagger-ui.html`
Especificação OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

### Usuários

| Método | Endpoint | Sucesso |
|--------|----------|---------|
| POST | `/usuarios` | 201 |
| GET | `/usuarios` | 200 |
| GET | `/usuarios/{id}` | 200 |
| PUT | `/usuarios/{id}` | 200 |
| DELETE | `/usuarios/{id}` | 204 |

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

### Exemplos JSON

Criar usuário:

```json
{ "nome": "Lucas Ribeiro", "email": "lucas@email.com" }
```

Criar restaurante:

```json
{
  "nome": "Cantina da Praça",
  "endereco": "Rua das Flores, 100",
  "tipoCozinha": "Italiana",
  "horarioFuncionamento": "Seg a Sáb, 11h às 23h",
  "donoUsuarioId": 1
}
```

Criar item:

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
- **404** recurso inexistente
- **409** conflito (email duplicado, exclusão com referências)
- **500** erro inesperado (sem stack trace ao cliente)

## Como testar

```bash
./mvnw clean verify
```

Relatório JaCoCo: `target/site/jacoco/index.html` (mínimo 80%).

Collection Postman: [`postman/Gestao-Restaurantes-Fase-2.postman_collection.json`](postman/Gestao-Restaurantes-Fase-2.postman_collection.json)

A collection cobre **todos os endpoints da API** (CRUDs completos, associações, cenários de erro com asserções de status e uma pasta final de limpeza com os DELETEs) e pode ser executada de ponta a ponta com *Run collection*. Variável `baseUrl` padrão: `http://localhost:8080`.

## Decisões e limitações

- CRUD de usuário é apoio técnico (não autenticação).
- `horario_funcionamento` é texto livre (sem cálculo aberto/fechado).
- `caminho_foto` é string; não há upload de arquivo.
- Tipo de usuário é classificação de negócio, não perfil Spring Security.
- Regra mínima do dono: usuário existente (FK + validação no caso de uso).

## Materiais de entrega

- Código-fonte neste repositório
- Docker Compose (`docker compose up --build`)
- Collection Postman (todos os endpoints + cenários de erro)
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Guia de arquitetura: `Guia_Tech_Challenge_Fase_2_Arquitetura_e_Plano_de_Execucao.pages`
- Vídeo (~5 min): *link a publicar*
