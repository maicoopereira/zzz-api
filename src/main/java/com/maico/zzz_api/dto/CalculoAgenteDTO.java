package com.maico.zzz_api.dto;

import lombok.Data;
import java.util.Map;

@Data
public class CalculoAgenteDTO {
    private String nome;
    private Integer nivelAtual;
    
    // Status Base Atualizados
    private Integer pvBase;
    private Integer atqBase;
    private Integer defBase;
    
    // Status de Combate
    private Integer atqMotor;
    private Integer atqTotal;
    
    // Map de Multiplicadores de Dano por Habilidade (Nome da Habilidade -> Multiplicador %)
    private Map<String, Double> multiplicadoresDano;

    // Dano esperado real por habilidade, já considerando ATQ final (com equipamento),
    // crítico esperado, bônus elemental e mitigação de defesa padrão.
    private Map<String, Double> danoEsperadoPorHabilidade;
}
