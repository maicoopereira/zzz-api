package com.maico.zzz_api.service;

import com.maico.zzz_api.dto.CalculoAgenteDTO;
import com.maico.zzz_api.dto.CalculoEquipeDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.model.Equipe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula o dano de uma Equipe de 3 Agentes aplicando a regra de sinergia v1:
 * ressonância elemental — se 2+ agentes da equipe compartilham o mesmo elemento,
 * cada um deles ganha um bônus fixo de Dano Elemental no cálculo.
 */
@Service
public class SinergiaEquipeService {

    private final CalculadoraStatusService calculadoraStatusService;

    @Value("${zzz.equipe.bonus-ressonancia-elemental}")
    private double bonusRessonanciaElemental;

    public SinergiaEquipeService(CalculadoraStatusService calculadoraStatusService) {
        this.calculadoraStatusService = calculadoraStatusService;
    }

    public CalculoEquipeDTO calcularEquipe(Equipe equipe) {
        if (equipe.getAgente1() == null || equipe.getAgente2() == null || equipe.getAgente3() == null) {
            throw new IllegalStateException("Equipe precisa dos 3 slots de Agente preenchidos para ser calculada.");
        }

        List<Agente> membros = List.of(equipe.getAgente1(), equipe.getAgente2(), equipe.getAgente3());

        Map<String, Long> contagemPorElemento = new HashMap<>();
        for (Agente membro : membros) {
            if (membro.getElemento() != null) {
                contagemPorElemento.merge(membro.getElemento(), 1L, Long::sum);
            }
        }

        List<String> elementosComRessonancia = contagemPorElemento.entrySet().stream()
                .filter(entry -> entry.getValue() >= 2)
                .map(Map.Entry::getKey)
                .toList();

        List<CalculoAgenteDTO> calculosAgentes = new ArrayList<>();
        double danoTotalAtaqueBasico = 0;

        for (Agente membro : membros) {
            double bonusExtra = elementosComRessonancia.contains(membro.getElemento()) ? bonusRessonanciaElemental : 0;
            CalculoAgenteDTO calculo = calculadoraStatusService.calcularStatusFinal(membro, bonusExtra);
            calculosAgentes.add(calculo);

            Double danoAtaqueBasico = calculo.getDanoEsperadoPorHabilidade() == null
                    ? null : calculo.getDanoEsperadoPorHabilidade().get("Ataque Basico");
            if (danoAtaqueBasico != null) {
                danoTotalAtaqueBasico += danoAtaqueBasico;
            }
        }

        CalculoEquipeDTO dto = new CalculoEquipeDTO();
        dto.setNomeEquipe(equipe.getNome());
        dto.setAgentes(calculosAgentes);
        dto.setElementosComRessonancia(elementosComRessonancia);
        dto.setDanoTotalEquipeAtaqueBasico(danoTotalAtaqueBasico);
        return dto;
    }
}
