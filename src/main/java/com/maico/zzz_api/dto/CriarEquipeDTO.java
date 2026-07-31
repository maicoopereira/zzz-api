package com.maico.zzz_api.dto;

import lombok.Data;

@Data
public class CriarEquipeDTO {
    private String nome;
    private Long agente1Id;
    private Long agente2Id;
    private Long agente3Id;
}
