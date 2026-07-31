package com.maico.zzz_api.seed;

import lombok.Data;

@Data
public class SeedMotorW {
    // Só usada para o agentes.json referenciar este Motor-W durante a carga; não vira coluna.
    private String chave;
    private String nome;
    private String rankMotor;
    private Integer nivel;
    private Integer ataqueBase;
    private String tipoStatusSecundario;
    private Double valorStatusSecundario;
}
