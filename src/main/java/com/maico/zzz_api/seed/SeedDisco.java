package com.maico.zzz_api.seed;

import lombok.Data;

@Data
public class SeedDisco {
    // Só usada para o agentes.json referenciar este Disco durante a carga; não vira coluna.
    private String chave;
    private String nomeConjunto;
    private Integer posicao;
    private String rankDisco;
    private Integer nivel;
    private String tipoStatusPrincipal;
    private Double valorStatusPrincipal;
    private SeedSubStatus subStatus1;
    private SeedSubStatus subStatus2;
    private SeedSubStatus subStatus3;
    private SeedSubStatus subStatus4;
}
