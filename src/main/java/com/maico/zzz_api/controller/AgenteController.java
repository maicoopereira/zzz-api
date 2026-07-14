package com.maico.zzz_api.controller;

import com.maico.zzz_api.dto.CalculoAgenteDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.repository.AgenteRepository;
import com.maico.zzz_api.service.CalculadoraStatusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/agentes")
public class AgenteController {

    private final AgenteRepository repository;
    private final CalculadoraStatusService calculadoraService;

    public AgenteController(AgenteRepository repository, CalculadoraStatusService calculadoraService) {
        this.repository = repository;
        this.calculadoraService = calculadoraService;
    }

    @GetMapping
    public List<Agente> listarTodos() {
        return repository.findAll();
    }

    // Endpoint novo que cospe a MATEMÁTICA calculada!
    @GetMapping("/calcular")
    public List<CalculoAgenteDTO> calcularStatusDeTodos() {
        List<Agente> agentes = repository.findAll();
        
        return agentes.stream()
                .map(calculadoraService::calcularStatusFinal)
                .collect(Collectors.toList());
    }
}
