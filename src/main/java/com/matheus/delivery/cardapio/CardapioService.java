package com.matheus.delivery.cardapio;

import com.matheus.delivery.common.ApiException;
import com.matheus.delivery.restaurante.RestauranteService;
import com.matheus.delivery.storage.ImagemStorage;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CardapioService {
    public record Dados(@NotBlank @Size(max = 120) String nome, @Size(max = 500) String descricao,
                        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal preco,
                        boolean disponivel) {}

    public record Resposta(Long id, String nome, String descricao, BigDecimal preco, boolean disponivel, String imagemUrl) {
        static Resposta de(ItemCardapio i) {
            return new Resposta(i.getId(), i.getNome(), i.getDescricao(), i.getPreco(), i.isDisponivel(),
                    ImagemStorage.url(i.getImagemChave()));
        }
    }

    private final ItemCardapioRepository repo;
    private final RestauranteService restaurantes;
    private final ImagemStorage imagens;
    private final CardapioCache cache;

    CardapioService(ItemCardapioRepository repo, RestauranteService restaurantes,
                    ImagemStorage imagens, CardapioCache cache) {
        this.repo = repo;
        this.restaurantes = restaurantes;
        this.imagens = imagens;
        this.cache = cache;
    }

    public List<Resposta> listar(Long restauranteId) {
        restaurantes.obter(restauranteId);
        return cache.obter(restauranteId, () -> repo.findByRestauranteIdAndRemovidoFalseOrderById(restauranteId)
                .stream().map(Resposta::de).toList());
    }

    public Resposta criar(Long restauranteId, Long usuarioId, Dados d) {
        restaurantes.doDono(restauranteId, usuarioId);
        var item = new ItemCardapio(restauranteId);
        item.atualizar(d.nome(), d.descricao(), d.preco(), d.disponivel());
        return salvar(item);
    }

    public Resposta atualizar(Long restauranteId, Long itemId, Long usuarioId, Dados d) {
        var item = doDono(restauranteId, itemId, usuarioId);
        item.atualizar(d.nome(), d.descricao(), d.preco(), d.disponivel());
        return salvar(item);
    }

    public void remover(Long restauranteId, Long itemId, Long usuarioId) {
        var item = doDono(restauranteId, itemId, usuarioId);
        item.remover(); // exclusão lógica: pedidos antigos continuam íntegros
        salvar(item);
    }

    public Resposta trocarImagem(Long restauranteId, Long itemId, Long usuarioId, MultipartFile arquivo) {
        var item = doDono(restauranteId, itemId, usuarioId);
        item.setImagemChave(imagens.salvar(arquivo));
        return salvar(item);
    }

    private ItemCardapio doDono(Long restauranteId, Long itemId, Long usuarioId) {
        restaurantes.doDono(restauranteId, usuarioId);
        return repo.findById(itemId)
                .filter(i -> i.getRestauranteId().equals(restauranteId) && !i.isRemovido())
                .orElseThrow(() -> ApiException.naoEncontrado("Item não encontrado"));
    }

    private Resposta salvar(ItemCardapio item) {
        var salvo = repo.save(item);          // já confirmado no banco
        cache.limpar(salvo.getRestauranteId());
        return Resposta.de(salvo);
    }
}
