package com.matheus.delivery.storage;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class ImagemController {
    private final ImagemStorage storage;

    ImagemController(ImagemStorage storage) { this.storage = storage; }

    @GetMapping("/imagens/{chave}")
    ResponseEntity<byte[]> ver(@PathVariable String chave) {
        var imagem = storage.buscar(chave);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(imagem.tipo())).body(imagem.bytes());
    }
}
