# ADR 0005 — Autenticação JWT stateless com autorização por papel (RBAC via TipoUsuario)

## Status
Aceita

## Contexto
A API precisa proteger seus endpoints: até então toda a superfície respondia sem
autenticação. O sistema já modela `TipoUsuario` (ex.: `Cliente`, `Dono de
Restaurante`), que representa naturalmente papéis de negócio. Era preciso escolher
um mecanismo de autenticação e um modelo de autorização **sem violar a Clean
Architecture** — o domínio e os casos de uso não podem depender de framework de
segurança.

## Decisão
- **Autenticação por JWT stateless (HS256).** `POST /auth/login` valida e-mail/senha
  e devolve um token assinado; o cliente o envia em `Authorization: Bearer <token>`.
  Não há sessão no servidor.
- **Senhas com BCrypt.** O hash é gerado na infraestrutura e apenas **armazenado**
  pelo domínio (`Usuario.senhaHash`); o domínio nunca cifra nada.
- **Autorização por papel (RBAC) reaproveitando `TipoUsuario`.** Os nomes dos tipos
  do usuário entram como *authorities* no token. Escritas de restaurante e de itens
  de cardápio exigem a autoridade `Dono de Restaurante`; as leituras exigem apenas
  autenticação; `POST /auth/login` e o cadastro (`POST /usuarios`) são públicos.

### Aderência à Clean Architecture
- Spring Security e a biblioteca JWT (`io.jsonwebtoken`) vivem **somente na
  `infrastructure`**. A regra ArchUnit que proíbe `org.springframework..` e
  `io.jsonwebtoken..` em `domain` e `application` garante isso automaticamente.
- A aplicação define as portas de saída `PasswordEncoderPort` e `TokenServicePort`;
  os adapters (`BCryptPasswordEncoderAdapter`, `JwtTokenServiceAdapter`) ficam na
  infraestrutura. O caso de uso `AutenticacaoService` orquestra sem conhecer BCrypt
  nem JWT.

## Consequências
- **Token reflete os papéis do momento do login.** Ao ganhar um novo tipo, o
  usuário precisa autenticar novamente para o token trazer a nova autoridade
  (trade-off natural do JWT stateless; evita estado de sessão no servidor).
- **Bootstrap sem deadlock.** Associar tipos a um usuário exige apenas autenticação
  (não a autoridade `Dono de Restaurante`), então um usuário recém-cadastrado
  consegue se tornar `Dono de Restaurante` e, após novo login, gerenciar
  restaurantes. Em um sistema real, conceder papéis seria uma ação administrativa —
  aqui é simplificado para a demonstração da fase.
- **Segredo e expiração externalizados** (`JWT_SECRET`, `JWT_EXPIRATION_MS`), com
  default apenas para desenvolvimento — em produção o segredo deve ser sobrescrito.
- Erros de segurança respondem no mesmo formato JSON do restante da API
  (`401` não autenticado, `403` sem permissão).

## Alternativas consideradas
- **HTTP Basic:** mais simples, mas menos realista para uma API REST e sem token
  para narrar na defesa.
- **Autorização só por autenticação (sem papéis):** descartada por desperdiçar o
  `TipoUsuario` já modelado, que mapeia diretamente para papéis.
- **OAuth2 Resource Server / provedor externo:** exagero para o escopo da fase.
