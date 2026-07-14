package com.maico.zzz_api.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class Habilidades {
    
    // 0 = Nada, 1 = A, 2 = B, 3 = C, 4 = D, 5 = E, 6 = F
    private Integer habilidadePrincipal; 
    
    // Níveis de 1 a 15
    private Integer ataqueBasico;
    private Integer esquiva;
    private Integer ataqueAssistencia;
    private Integer ataqueEspecial;
    private Integer ataqueCadeia;
}
