# API de Delivery

API REST em Java 21 e Spring Boot: restaurantes, cardápio, pedidos e acompanhamento em tempo real.

**Stack:** Spring Security + JWT, PostgreSQL + Flyway, Redis, S3 (SeaweedFS local), SSE, Swagger, JUnit + Testcontainers.

## Como rodar

Precisa apenas de Docker.

```bash
cp .env.example .env
docker compose up --build
```

Swagger: http://localhost:8080/swagger-ui.html

Testes (JDK 21, Maven e Docker): `mvn verify`

## Passo a passo

1. `POST /auth/registro` com `{"nome","email","senha","perfil":"RESTAURANTE"}` e guarde o token.
2. `POST /restaurantes` e depois `POST /restaurantes/{id}/cardapio`.
3. Registre um `CLIENTE` e faça `POST /pedidos`.
4. Acompanhe em um terminal:
   `curl -N -H "Authorization: Bearer $TOKEN" http://localhost:8080/pedidos/1/eventos`
5. Com o token do restaurante, `PATCH /pedidos/1/status` com `{"status":"EM_PREPARO"}`.

Upload: `curl -X PUT -H "Authorization: Bearer $TOKEN" -F arquivo=@foto.jpg http://localhost:8080/restaurantes/1/imagem`

## Roteiro de estudo

| Tema | Onde olhar |
|---|---|
| Autenticação e perfis | `auth/SecurityConfig`, `auth/AuthService` |
| Autorização por dono | `RestauranteService.doDono`, `PedidoService.acessivel` |
| Regras de status | `pedido/StatusPedido` |
| Cache-aside | `cardapio/CardapioCache` |
| Upload seguro | `storage/ImagemStorage` |
| Tempo real | `pedido/PedidoEventos` |

## Decisões e limitações

- Monólito organizado por módulo: simples de rodar e de explicar.
- O pedido copia nome e preço do item; o total é calculado no servidor.
- `@Version` impede alterações simultâneas no mesmo pedido.
- As imagens são servidas pela própria API, sem expor o bucket.
- SSE em memória vale para uma instância. Para várias, o próximo passo é Redis Pub/Sub.
- Qualquer pessoa pode se registrar como restaurante; não há aprovação, limite de requisições nem refresh token.
- As senhas do `docker-compose.yml` são só para desenvolvimento local.

O desenho original está em [docs/design.md](docs/design.md).
