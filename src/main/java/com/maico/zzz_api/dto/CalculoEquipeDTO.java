package com.maico.zzz_api.dto;

import lombok.Data;

import java.util.List;

@Data
public class CalculoEquipeDTO {
    private String nomeEquipe;

    private List<CalculoAgenteDTO> agentes;

    // Elementos que tinham 2+ agentes na equipe e por isso ativaram o bônus de ressonância
    private List<String> elementosComRessonancia;

    // Soma do dano esperado de "Ataque Basico" dos 3 agentes, já com ressonância aplicada
    private double danoTotalEquipeAtaqueBasico;
}
