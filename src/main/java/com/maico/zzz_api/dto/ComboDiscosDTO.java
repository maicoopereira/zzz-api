package com.maico.zzz_api.dto;

import com.maico.zzz_api.model.Disco;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ComboDiscosDTO {
    private String habilidadeAlvo;

    private List<Disco> discosEscolhidos;

    // Nome do conjunto -> número de peças ativas nessa combinação
    private Map<String, Integer> conjuntosAtivos;

    // Score usado para ranquear combinações durante a busca (proporcional ao dano, não é o dano em si)
    private double scoreOtimizacao;

    private DanoEsperadoDTO danoEsperado;
}
