package com.maico.zzz_api.controller;

import com.maico.zzz_api.dto.ComboDiscosDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.repository.AgenteRepository;
import com.maico.zzz_api.service.OtimizadorDiscoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agentes")
public class OtimizadorController {

    private final AgenteRepository agenteRepository;
    private final OtimizadorDiscoService otimizadorDiscoService;

    public OtimizadorController(AgenteRepository agenteRepository, OtimizadorDiscoService otimizadorDiscoService) {
        this.agenteRepository = agenteRepository;
        this.otimizadorDiscoService = otimizadorDiscoService;
    }

    @GetMapping("/{id}/otimizar-discos")
    public ResponseEntity<ComboDiscosDTO> otimizarDiscos(@PathVariable Long id,
                                                           @RequestParam(required = false) String habilidade) {
        Agente agente = agenteRepository.findById(id).orElse(null);
        if (agente == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(otimizadorDiscoService.otimizar(agente, habilidade));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> tratarErroDeOtimizacao(IllegalStateException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
