package com.maico.zzz_api.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class SubStatus {
    private String tipo;
    private Double valor;
    
    // Representa quantas vezes esse substatus foi melhorado (+1, +2, etc)
    private Integer upgrades = 0;
}
