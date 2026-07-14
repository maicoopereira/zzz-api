package com.maico.zzz_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "motores_w")
public class MotorW {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String rankMotor; // S, A, B
    private Integer nivel; // Até 60
    
    // Status Base (Ex: ATQ Base)
    private Integer ataqueBase;
    
    // O status secundário varia por motor (ex: Taxa Crítica, Impacto, etc.)
    private String tipoStatusSecundario;
    private Double valorStatusSecundario;
}
