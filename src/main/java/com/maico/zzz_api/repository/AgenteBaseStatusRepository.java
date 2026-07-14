package com.maico.zzz_api.repository;

import com.maico.zzz_api.model.AgenteBaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgenteBaseStatusRepository extends JpaRepository<AgenteBaseStatus, Long> {
    Optional<AgenteBaseStatus> findByNomeAgenteAndNivel(String nomeAgente, Integer nivel);
}
