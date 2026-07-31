package com.maico.zzz_api.seed;

import lombok.Data;

import java.util.List;

@Data
public class SeedAgente {
    private String nome;
    private String faccao;
    private String elemento;
    private String classe;
    private String rankAgente;
    private Integer nivel;

    private Integer habilidadePrincipal;
    private Integer ataqueBasico;
    private Integer esquiva;
    private Integer ataqueAssistencia;
    private Integer ataqueEspecial;
    private Integer ataqueCadeia;

    // Chaves (SeedMotorW.chave / SeedDisco.chave) resolvidas na carga; podem ser nulas.
    private String motorWChave;
    private List<String> discoChaves;
}
