package com.matheus.delivery.storage;

import com.matheus.delivery.common.ApiException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@Service
public class ImagemStorage {
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    public record Imagem(byte[] bytes, String tipo) {}

    private final S3Client s3;
    private final String bucket;

    ImagemStorage(S3Client s3, @Value("${app.s3.bucket}") String bucket) {
        this.s3 = s3;
        this.bucket = bucket;
    }

    /** Valida pelo conteúdo (não pela extensão) e devolve a chave gerada. */
    public String salvar(MultipartFile arquivo) {
        try {
            var bytes = arquivo.getBytes();
            String extensao = comeca(bytes, PNG) ? "png" : comeca(bytes, JPEG) ? "jpg" : null;
            if (extensao == null) throw ApiException.invalido("Envie uma imagem JPEG ou PNG");
            var nome = UUID.randomUUID() + "." + extensao;
            var tipo = extensao.equals("png") ? "image/png" : "image/jpeg";
            s3.putObject(p -> p.bucket(bucket).key(nome).contentType(tipo), RequestBody.fromBytes(bytes));
            return nome;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Imagem buscar(String chave) {
        try {
            var objeto = s3.getObjectAsBytes(g -> g.bucket(bucket).key(chave));
            return new Imagem(objeto.asByteArray(), objeto.response().contentType());
        } catch (NoSuchKeyException e) {
            throw ApiException.naoEncontrado("Imagem não encontrada");
        }
    }

    public static String url(String chave) { return chave == null ? null : "/imagens/" + chave; }

    private static boolean comeca(byte[] dados, byte[] prefixo) {
        return dados.length >= prefixo.length && Arrays.equals(dados, 0, prefixo.length, prefixo, 0, prefixo.length);
    }
}
