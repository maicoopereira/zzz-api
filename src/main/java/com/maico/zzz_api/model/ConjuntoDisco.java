package com.maico.zzz_api.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Bônus de conjunto de Discos por número de peças equipadas do mesmo nomeConjunto.
 * Simplificação: bônus condicionais/proc do jogo (gatilho de anomalia, esquiva, etc.)
 * são aproximados aqui como uma contribuição fixa/percentual a um único status.
 */
@Data
@Entity
@Table(name = "dicionario_conjunto_disco")
public class ConjuntoDisco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome; // deve casar com Disco.nomeConjunto

    private String tipoBonus2Peca; // label de TipoStatus
    private Double valorBonus2Peca;
    private String descricao2Peca;

    private String tipoBonus4Peca;
    private Double valorBonus4Peca;
    private String descricao4Peca;
}
