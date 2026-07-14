package com.maico.zzz_api.model;

import java.util.Arrays;
import java.util.Optional;

public enum TipoStatus {
    PV("PV"),
    PV_PERCENTUAL("PV%"),
    ATQ("ATQ"),
    ATQ_PERCENTUAL("ATQ%"),
    DEF("DEF"),
    DEF_PERCENTUAL("DEF%"),
    TAXA_CRITICA("Taxa Crítica"),
    DANO_CRITICO("Dano Crítico"),
    DANO_ELEMENTAL("Dano Elemental"),
    IMPACTO("Impacto"),
    MAESTRIA_ANOMALIA("Maestria de Anomalia"),
    PROFICIENCIA_ANOMALIA("Proficiência de Anomalia"),
    TAXA_PERFURACAO("Taxa de Perfuração"),
    PERFURACAO("Perfuração"),
    RECUPERACAO_ENERGIA("Recuperação de Energia");

    private final String label;

    TipoStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Optional<TipoStatus> fromLabel(String label) {
        if (label == null) return Optional.empty();
        return Arrays.stream(values())
                .filter(t -> t.label.equalsIgnoreCase(label.trim()))
                .findFirst();
    }
}
