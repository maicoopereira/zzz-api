package com.maico.zzz_api.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "discos")
public class Disco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeConjunto; // Ex: Woodpecker Electro, Puffer Electro
    private Integer posicao; // 1 a 6
    private String rankDisco; // S, A, B
    private Integer nivel; // S: 15, A: 12, B: 12

    // Status Principal (Slot 1=PV, 2=ATQ, 3=DEF, 4-6=Variáveis)
    private String tipoStatusPrincipal;
    private Double valorStatusPrincipal;

    // SubStatus 1
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="tipo", column=@Column(name="sub1_tipo")),
        @AttributeOverride(name="valor", column=@Column(name="sub1_valor")),
        @AttributeOverride(name="upgrades", column=@Column(name="sub1_upgrades"))
    })
    private SubStatus subStatus1;

    // SubStatus 2
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="tipo", column=@Column(name="sub2_tipo")),
        @AttributeOverride(name="valor", column=@Column(name="sub2_valor")),
        @AttributeOverride(name="upgrades", column=@Column(name="sub2_upgrades"))
    })
    private SubStatus subStatus2;

    // SubStatus 3
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="tipo", column=@Column(name="sub3_tipo")),
        @AttributeOverride(name="valor", column=@Column(name="sub3_valor")),
        @AttributeOverride(name="upgrades", column=@Column(name="sub3_upgrades"))
    })
    private SubStatus subStatus3;

    // SubStatus 4
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="tipo", column=@Column(name="sub4_tipo")),
        @AttributeOverride(name="valor", column=@Column(name="sub4_valor")),
        @AttributeOverride(name="upgrades", column=@Column(name="sub4_upgrades"))
    })
    private SubStatus subStatus4;
}
