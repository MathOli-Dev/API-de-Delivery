# API de Delivery: desenho do projeto

## Intenção

Peça de portfólio para o GitHub que também sirva de estudo. O código deve ser simples de ler e de explicar numa entrevista.

## Objetivos e limites

- **Entra:** cadastro de restaurantes, cardápio, pedidos, acompanhamento em tempo real, cache com Redis e imagens no S3.
- **Fica fora:** pagamento, app de entregador, mapa, avaliações e cupons.
- **Evitar:** abstrações que não resolvem um problema real e fases que deixem o projeto sem rodar.
- **Restrição:** tudo precisa rodar localmente com `docker compose`, sem conta na AWS.

## Abordagens consideradas

| Abordagem | Ganho | Custo |
|---|---|---|
| **Monólito em camadas por módulo (escolhida)** | Fácil de estudar e rodar | Não demonstra sistemas distribuídos |
| Hexagonal | Regras isoladas e testáveis | Muitas classes extras |
| Microsserviços com fila | Mostra mensageria | Muito esforço em infraestrutura |

## Tecnologia (proposta)

Java 21, Spring Boot, Maven, PostgreSQL, Flyway, Spring Data JPA, Spring Security com JWT, Redis, AWS SDK v2 para S3, SeaweedFS como S3 local, springdoc (Swagger), JUnit 5 e Testcontainers.

Módulos: `auth`, `restaurante`, `cardapio`, `pedido`, `storage` e `common`.

## Entidades

| Entidade | Campos principais |
|---|---|
| Usuario | id, nome, email (único), senhaHash, perfil (`CLIENTE` ou `RESTAURANTE`) |
| Restaurante | id, donoId, nome, descricao, endereco, aberto, imagemChave |
| ItemCardapio | id, restauranteId, nome, descricao, preco, disponivel, imagemChave |
| Pedido | id, clienteId, restauranteId, status, total, enderecoEntrega, criadoEm, versao |
| ItemPedido | id, pedidoId, itemCardapioId, nome, precoUnitario, quantidade |

Valores em `BigDecimal`. O item do pedido copia nome e preço, para que mudanças no cardápio não alterem pedidos antigos. O total é calculado no servidor.

## Rotas

| Método e rota | Quem acessa |
|---|---|
| `POST /auth/registro`, `POST /auth/login` | Público |
| `GET /restaurantes`, `GET /restaurantes/{id}`, `GET /restaurantes/{id}/cardapio` | Público |
| `POST /restaurantes`, `PUT /restaurantes/{id}` | Dono |
| `POST /restaurantes/{id}/cardapio`, `PUT` e `DELETE .../cardapio/{itemId}` | Dono |
| `PUT /restaurantes/{id}/imagem`, `PUT .../cardapio/{itemId}/imagem` | Dono |
| `POST /pedidos`, `GET /pedidos/meus` | Cliente |
| `GET /restaurantes/{id}/pedidos` | Dono |
| `GET /pedidos/{id}`, `GET /pedidos/{id}/eventos` (SSE) | Cliente do pedido ou dono |
| `PATCH /pedidos/{id}/status` | Dono |
| `POST /pedidos/{id}/cancelamento` | Cliente do pedido ou dono |

## Status do pedido

`RECEBIDO` → `EM_PREPARO` → `SAIU_PARA_ENTREGA` → `ENTREGUE`

- O cliente cancela apenas em `RECEBIDO`.
- O restaurante cancela em `RECEBIDO` ou `EM_PREPARO`.
- Qualquer outra transição retorna 409. O campo `versao` impede duas alterações simultâneas.

## Regras principais

- Senhas com BCrypt. Além do perfil, toda operação confere se o recurso pertence ao usuário.
- Um pedido tem itens de um único restaurante, aberto, e só itens disponíveis.
- **Redis:** guarda o cardápio por restaurante, com expiração, e é limpo a cada alteração.
- **S3:** aceita JPEG ou PNG de até 2 MB, valida o conteúdo, gera o nome no servidor e grava só a chave no banco.
- **SSE:** envia o status atual ao conectar e cada mudança após a gravação no banco. As conexões ficam em memória, então vale para uma única instância. O cliente precisa enviar o JWT no cabeçalho, o que o `EventSource` do navegador não permite.

## Testes

Testes unitários para as transições de status e o cálculo do total. Testes de integração com Testcontainers para autorização e fluxo do pedido.

## Fases

1. Restaurantes e cardápio, com PostgreSQL e testes. As rotas de escrita ficam abertas só nesta fase, em ambiente local.
2. Login com JWT, controle de dono e pedidos.
3. Cache com Redis.
4. Upload de imagens.
5. Acompanhamento com SSE.

Cada fase termina com o projeto rodando e o README atualizado.

## A critério de quem implementar

Formato das respostas de erro, paginação, nomes de classes e tempo de expiração do cache.
