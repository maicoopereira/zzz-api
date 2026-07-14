package com.maico.zzz_api.model;

import lombok.Data;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "agentes")
public class Agente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identidade
    private String nome;
    private String faccao;
    private String elemento;
    private String classe;
    private String rankAgente; 

    // Níveis e Progressão
    private Integer nivel; // Até 60
    private Integer cinema; // Até 6

    // Status Base
    private Integer pv;
    private Integer atq;
    private Integer def;
    private Integer impacto;

    // Status Avançados (Combate)
    private Double taxaCritica;       
    private Double danoCritico;       
    private Integer maestriaAnomalia; 
    private Integer proficienciaAnomalia; 
    
    // Perfil de Perfuração e Energia
    private Double taxaPerfuracao;    
    private Integer perfuracao;       
    private Double recuperacaoEnergia; 

    // Bônus Elementais
    private Double bonusDanoElemental; 

    // --- RELACIONAMENTOS DE ARQUITETURA --- //

    // Habilidades Agrupadas (Embutidas na mesma tabela)
    @Embedded
    private Habilidades habilidades;

    // Motor-W (Relação de muitos agentes podendo equipar um Motor-W do inventário)
    @ManyToOne
    @JoinColumn(name = "motor_w_id")
    private MotorW motorW;

    // Slots de Discos Fixos (Garante que só existem 6 espaços)
    @ManyToOne
    @JoinColumn(name = "disco_1_id")
    private Disco disco1;

    @ManyToOne
    @JoinColumn(name = "disco_2_id")
    private Disco disco2;

    @ManyToOne
    @JoinColumn(name = "disco_3_id")
    private Disco disco3;

    @ManyToOne
    @JoinColumn(name = "disco_4_id")
    private Disco disco4;

    @ManyToOne
    @JoinColumn(name = "disco_5_id")
    private Disco disco5;

    @ManyToOne
    @JoinColumn(name = "disco_6_id")
    private Disco disco6;
}
