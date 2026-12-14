package com.matheus.delivery.cardapio;

import com.matheus.delivery.cardapio.CardapioService.Resposta;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Cache-aside: lê do Redis; se não houver, busca no banco e guarda. Se o Redis cair, a API continua. */
@Component
class CardapioCache {
    private static final Logger log = LoggerFactory.getLogger(CardapioCache.class);
    private static final Duration VALIDADE = Duration.ofMinutes(10);

    private final StringRedisTemplate redis;
    private final JsonMapper json;

    CardapioCache(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    List<Resposta> obter(Long restauranteId, Supplier<List<Resposta>> banco) {
        try {
            var salvo = redis.opsForValue().get(chave(restauranteId));
            if (salvo != null) return json.readValue(salvo, new TypeReference<List<Resposta>>() {});
        } catch (DataAccessException e) {
            log.warn("Redis indisponível na leitura", e);
            return banco.get();
        }
        var itens = banco.get();
        try {
            redis.opsForValue().set(chave(restauranteId), json.writeValueAsString(itens), VALIDADE);
        } catch (DataAccessException e) {
            log.warn("Redis indisponível na escrita", e);
        }
        return itens;
    }

    void limpar(Long restauranteId) {
        try {
            redis.delete(chave(restauranteId));
        } catch (DataAccessException e) {
            log.warn("Não foi possível limpar o cache; expira em {}", VALIDADE, e);
        }
    }

    private static String chave(Long id) { return "cardapio:" + id; }
}
