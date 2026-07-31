package com.maico.zzz_api.model;

import lombok.Data;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "equipes")
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    // Slots de Agente Fixos (Garante que toda equipe tem exatamente 3 personagens)
    @ManyToOne
    @JoinColumn(name = "agente_1_id")
    private Agente agente1;

    @ManyToOne
    @JoinColumn(name = "agente_2_id")
    private Agente agente2;

    @ManyToOne
    @JoinColumn(name = "agente_3_id")
    private Agente agente3;
}
