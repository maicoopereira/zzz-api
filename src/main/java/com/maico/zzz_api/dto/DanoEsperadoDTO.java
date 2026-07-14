package com.maico.zzz_api.dto;

import lombok.Data;
import java.util.Map;

@Data
public class DanoEsperadoDTO {
    private String nome;
    private Integer nivelAtual;
    private double atqFinal;
    private double fatorCritico;

    // Nome da habilidade -> dano esperado (número absoluto, não %)
    private Map<String, Double> danoEsperadoPorHabilidade;
}
