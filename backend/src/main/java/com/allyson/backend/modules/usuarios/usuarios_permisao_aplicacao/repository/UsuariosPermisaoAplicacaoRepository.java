package com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.model.UsuariosPermisaoAplicacaoModel;

import java.util.Optional;
import java.util.UUID;

public interface UsuariosPermisaoAplicacaoRepository
        extends JpaRepository<UsuariosPermisaoAplicacaoModel, Integer> {

    @Query("""
                SELECT p.nivelAcesso
                FROM UsuariosPermisaoAplicacaoModel p
                WHERE p.idFrontendUsuario = :idFrontend
            """)
    Optional<Integer> buscarNivelAcessoUsuario(@Param("idFrontend") UUID idFrontend);
}