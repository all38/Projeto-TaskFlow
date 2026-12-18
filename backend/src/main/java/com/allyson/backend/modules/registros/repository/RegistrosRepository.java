package com.allyson.backend.modules.registros.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.allyson.backend.modules.registros.model.RegistrosModel;

public interface RegistrosRepository extends  JpaRepository<RegistrosModel, Long>{
    
}
