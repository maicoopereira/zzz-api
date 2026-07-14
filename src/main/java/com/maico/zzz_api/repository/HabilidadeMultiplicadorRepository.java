package com.maico.zzz_api.repository;

import com.maico.zzz_api.model.HabilidadeMultiplicador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HabilidadeMultiplicadorRepository extends JpaRepository<HabilidadeMultiplicador, Long> {
    Optional<HabilidadeMultiplicador> findByNomeAgenteAndTipoHabilidadeAndNivel(String nomeAgente, String tipoHabilidade, Integer nivel);
}
