# ADR 0005 — Autenticação JWT stateless com autorização por papel (RBAC via TipoUsuario)

## Status

Aceita

## Contexto

Até esta fase a API respondia tudo sem autenticação, e eu precisava fechar isso. Um detalhe facilitou: o sistema já modelava `TipoUsuario` (`Cliente`, `Dono de Restaurante`), que é basicamente um papel de negócio esperando para ser usado. Então a decisão foi menos "como inventar papéis" e mais "que mecanismo de autenticação usar sem violar a Clean Architecture" — porque domínio e casos de uso não podem depender de framework de segurança.

## Decisão

- **JWT stateless (HS256).** `POST /auth/login` valida e-mail e senha e devolve um token assinado; daí em diante o cliente manda `Authorization: Bearer <token>`. Sem sessão no servidor.
- **Senha com BCrypt.** O hash é gerado na infraestrutura; o domínio só armazena (`Usuario.senhaHash`), nunca cifra nada.
- **RBAC reaproveitando `TipoUsuario`.** Os nomes dos tipos do usuário viram as *authorities* do token. Escrever restaurante e itens de cardápio exige a autoridade `Dono de Restaurante`; ler exige apenas estar autenticado; login e cadastro (`POST /usuarios`) são públicos.

### Como isso respeita a Clean Architecture

Spring Security e a biblioteca de JWT (`io.jsonwebtoken`) ficam presas na `infrastructure` — e não é promessa, é garantido pela regra ArchUnit que proíbe `org.springframework..` e `io.jsonwebtoken..` em `domain` e `application`. A aplicação só define as portas de saída `PasswordEncoderPort` e `TokenServicePort`; os adapters concretos (`BCryptPasswordEncoderAdapter`, `JwtTokenServiceAdapter`) moram na infra. O `AutenticacaoService` orquestra o login sem nunca saber que por baixo tem BCrypt e JWT.

## Consequências

- **O token reflete os papéis do momento do login.** Quem ganha um tipo novo precisa logar de novo para o token trazer a autoridade. É o preço do JWT stateless, e preferi pagá-lo a manter estado de sessão no servidor.
- **Bootstrap sem deadlock.** Associar tipos a um usuário exige só autenticação, não a autoridade de dono. Assim um usuário recém-criado consegue virar `Dono de Restaurante` e, depois de relogar, gerenciar restaurantes. Num sistema real conceder papel seria ação administrativa; aqui simplifiquei para a demonstração da fase.
- **Segredo e expiração ficam fora do código** (`JWT_SECRET`, `JWT_EXPIRATION_MS`), com default só de desenvolvimento — em produção o segredo tem de ser sobrescrito.
- Erro de segurança responde no mesmo formato JSON do resto da API (`401` sem autenticação, `403` sem permissão).

## Alternativas que considerei

- **HTTP Basic:** mais simples, mas pouco realista para uma API REST e sem token para eu mostrar na defesa.
- **Só autenticação, sem papéis:** descartei porque jogaria fora o `TipoUsuario` que já existia e mapeia direto para papel.
- **OAuth2 Resource Server / provedor externo:** exagero para o tamanho da fase.
