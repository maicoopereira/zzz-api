package com.maico.zzz_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "dicionario_agente_status")
public class AgenteBaseStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeAgente;
    private Integer nivel;
    
    private Integer pvBase;
    private Integer atqBase;
    private Integer defBase;
}
