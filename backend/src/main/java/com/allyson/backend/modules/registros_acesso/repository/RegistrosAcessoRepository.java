package com.allyson.backend.modules.registros_acesso.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.allyson.backend.modules.registros_acesso.model.RegistrosAcessoModel;

public interface RegistrosAcessoRepository extends  JpaRepository<RegistrosAcessoModel, Long>{
    
} 
