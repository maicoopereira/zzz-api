package com.maico.zzz_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "dicionario_habilidade_multiplicador")
public class HabilidadeMultiplicador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeAgente;
    private String tipoHabilidade; // "Ataque Básico", "Especial", etc
    private Integer nivel;
    private Double multiplicadorDanoPorcento; // Ex: 153.5 para 153.5%
}
