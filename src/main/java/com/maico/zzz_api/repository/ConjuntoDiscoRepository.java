package com.maico.zzz_api.repository;

import com.maico.zzz_api.model.ConjuntoDisco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConjuntoDiscoRepository extends JpaRepository<ConjuntoDisco, Long> {
    Optional<ConjuntoDisco> findByNome(String nome);
}
