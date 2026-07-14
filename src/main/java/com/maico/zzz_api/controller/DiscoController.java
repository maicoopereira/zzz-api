package com.maico.zzz_api.controller;

import com.maico.zzz_api.model.Disco;
import com.maico.zzz_api.repository.DiscoRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/discos")
public class DiscoController {

    private final DiscoRepository repository;

    public DiscoController(DiscoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Disco> listar(@RequestParam(required = false) Integer posicao) {
        if (posicao != null) {
            return repository.findByPosicao(posicao);
        }
        return repository.findAll();
    }
}
