package com.maico.zzz_api.repository;

import com.maico.zzz_api.model.Disco;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscoRepository extends JpaRepository<Disco, Long> {
    List<Disco> findByPosicao(Integer posicao);
}
