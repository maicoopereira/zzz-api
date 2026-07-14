package com.maico.zzz_api.repository;

import com.maico.zzz_api.model.MotorW;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MotorWRepository extends JpaRepository<MotorW, Long> {
}
