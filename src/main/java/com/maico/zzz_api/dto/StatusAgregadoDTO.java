package com.maico.zzz_api.dto;

import lombok.Data;

/**
 * Soma das contribuições de equipamento (Motor-W + Discos + bônus de conjunto)
 * para cada status, a ser somada aos status base do Agente.
 */
@Data
public class StatusAgregadoDTO {
    private double atqFlat = 0;
    private double atqPercent = 0;
    private double pvFlat = 0;
    private double pvPercent = 0;
    private double defFlat = 0;
    private double defPercent = 0;
    private double taxaCritica = 0;
    private double danoCritico = 0;
    private double bonusDanoElemental = 0;
    private double impacto = 0;
    private double maestriaAnomalia = 0;
    private double proficienciaAnomalia = 0;
    private double taxaPerfuracao = 0;
    private double perfuracao = 0;
    private double recuperacaoEnergia = 0;
}
