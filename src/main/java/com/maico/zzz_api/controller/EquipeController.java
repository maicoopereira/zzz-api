package com.maico.zzz_api.controller;

import com.maico.zzz_api.dto.CalculoEquipeDTO;
import com.maico.zzz_api.dto.CriarEquipeDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.model.Equipe;
import com.maico.zzz_api.repository.AgenteRepository;
import com.maico.zzz_api.repository.EquipeRepository;
import com.maico.zzz_api.service.SinergiaEquipeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/equipes")
public class EquipeController {

    private final EquipeRepository equipeRepository;
    private final AgenteRepository agenteRepository;
    private final SinergiaEquipeService sinergiaEquipeService;

    public EquipeController(EquipeRepository equipeRepository, AgenteRepository agenteRepository,
                             SinergiaEquipeService sinergiaEquipeService) {
        this.equipeRepository = equipeRepository;
        this.agenteRepository = agenteRepository;
        this.sinergiaEquipeService = sinergiaEquipeService;
    }

    @GetMapping
    public List<Equipe> listarTodas() {
        return equipeRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Equipe> criar(@RequestBody CriarEquipeDTO dados) {
        Agente agente1 = agenteRepository.findById(dados.getAgente1Id())
                .orElseThrow(() -> new IllegalStateException("Agente " + dados.getAgente1Id() + " não encontrado."));
        Agente agente2 = agenteRepository.findById(dados.getAgente2Id())
                .orElseThrow(() -> new IllegalStateException("Agente " + dados.getAgente2Id() + " não encontrado."));
        Agente agente3 = agenteRepository.findById(dados.getAgente3Id())
                .orElseThrow(() -> new IllegalStateException("Agente " + dados.getAgente3Id() + " não encontrado."));

        Equipe equipe = new Equipe();
        equipe.setNome(dados.getNome());
        equipe.setAgente1(agente1);
        equipe.setAgente2(agente2);
        equipe.setAgente3(agente3);

        return ResponseEntity.ok(equipeRepository.save(equipe));
    }

    @GetMapping("/{id}/calcular")
    public ResponseEntity<CalculoEquipeDTO> calcular(@PathVariable Long id) {
        Equipe equipe = equipeRepository.findById(id).orElse(null);
        if (equipe == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(sinergiaEquipeService.calcularEquipe(equipe));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> tratarErro(IllegalStateException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
