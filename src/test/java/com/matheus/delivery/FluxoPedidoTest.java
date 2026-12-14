package com.matheus.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.jwt.secret=segredo-apenas-para-testes-com-32-bytes",
        "app.s3.create-bucket=false"
})
class FluxoPedidoTest {

    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Container @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>("redis:8-alpine").withExposedPorts(6379);

    @Value("${local.server.port}")
    int porta;

    private final HttpClient http = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void autorizacaoECicloDoPedido() throws Exception {
        var dono = registrar("dono@teste.com", "RESTAURANTE");
        var outro = registrar("outro@teste.com", "RESTAURANTE");
        var cliente = registrar("cliente@teste.com", "CLIENTE");

        var restaurante = corpo(chamar("POST", "/restaurantes", dono,
                "{\"nome\":\"Cantina\",\"endereco\":\"Rua A\",\"aberto\":true}"), 201).path("id").asLong();
        var cardapio = "/restaurantes/" + restaurante + "/cardapio";
        var item = "{\"nome\":\"Pizza\",\"preco\":40.00,\"disponivel\":true}";

        assertEquals(403, chamar("POST", cardapio, outro, item).statusCode());
        var itemId = corpo(chamar("POST", cardapio, dono, item), 201).path("id").asLong();
        assertEquals(200, chamar("GET", cardapio, null, null).statusCode());
        assertEquals(200, chamar("GET", cardapio, null, null).statusCode()); // vindo do cache

        var pedido = corpo(chamar("POST", "/pedidos", cliente, "{\"restauranteId\":" + restaurante
                + ",\"enderecoEntrega\":\"Rua B\",\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":2}]}"), 201);
        var url = "/pedidos/" + pedido.path("id").asLong();
        assertEquals(80, pedido.path("total").asInt());

        assertEquals(401, chamar("GET", url, null, null).statusCode());
        assertEquals(403, chamar("GET", url, outro, null).statusCode());
        assertEquals(409, chamar("PATCH", url + "/status", dono, "{\"status\":\"ENTREGUE\"}").statusCode());
        assertEquals(200, chamar("PATCH", url + "/status", dono, "{\"status\":\"EM_PREPARO\"}").statusCode());
        assertEquals(409, chamar("POST", url + "/cancelamento", cliente, null).statusCode());
    }

    private String registrar(String email, String perfil) throws Exception {
        var corpo = "{\"nome\":\"Teste\",\"email\":\"" + email + "\",\"senha\":\"senha-forte\",\"perfil\":\"" + perfil + "\"}";
        return corpo(chamar("POST", "/auth/registro", null, corpo), 201).path("token").asString();
    }

    private HttpResponse<String> chamar(String metodo, String caminho, String token, String corpo) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho))
                .header("Content-Type", "application/json")
                .method(metodo, corpo == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corpo));
        if (token != null) req.header("Authorization", "Bearer " + token);
        return http.send(req.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode corpo(HttpResponse<String> resposta, int esperado) {
        assertEquals(esperado, resposta.statusCode(), resposta.body());
        return json.readTree(resposta.body());
    }
}
