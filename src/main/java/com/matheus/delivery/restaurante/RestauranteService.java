package com.matheus.delivery.restaurante;

import com.matheus.delivery.common.ApiException;
import com.matheus.delivery.storage.ImagemStorage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RestauranteService {
    public record Dados(@NotBlank @Size(max = 120) String nome, @Size(max = 500) String descricao,
                        @NotBlank @Size(max = 250) String endereco, boolean aberto) {}

    public record Resposta(Long id, String nome, String descricao, String endereco, boolean aberto, String imagemUrl) {
        static Resposta de(Restaurante r) {
            return new Resposta(r.getId(), r.getNome(), r.getDescricao(), r.getEndereco(), r.isAberto(),
                    ImagemStorage.url(r.getImagemChave()));
        }
    }

    private final RestauranteRepository repo;
    private final ImagemStorage imagens;

    RestauranteService(RestauranteRepository repo, ImagemStorage imagens) {
        this.repo = repo;
        this.imagens = imagens;
    }

    public List<Resposta> listar(int pagina) {
        var page = PageRequest.of(Math.max(pagina, 0), 20, Sort.by("id"));
        return repo.findAll(page).map(Resposta::de).getContent();
    }

    public Resposta buscar(Long id) { return Resposta.de(obter(id)); }

    public Resposta criar(Long donoId, Dados d) { return salvar(new Restaurante(donoId), d); }

    public Resposta atualizar(Long id, Long usuarioId, Dados d) { return salvar(doDono(id, usuarioId), d); }

    public Resposta trocarImagem(Long id, Long usuarioId, MultipartFile arquivo) {
        var r = doDono(id, usuarioId);
        r.setImagemChave(imagens.salvar(arquivo));
        return Resposta.de(repo.save(r));
    }

    public Restaurante obter(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Restaurante não encontrado"));
    }

    public Restaurante doDono(Long id, Long usuarioId) {
        var r = obter(id);
        if (!r.getDonoId().equals(usuarioId)) throw ApiException.proibido();
        return r;
    }

    private Resposta salvar(Restaurante r, Dados d) {
        r.atualizar(d.nome(), d.descricao(), d.endereco(), d.aberto());
        return Resposta.de(repo.save(r));
    }
}
