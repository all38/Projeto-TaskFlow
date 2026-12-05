package com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.model;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "Niveis_Acesso_Usuarios_Aplicacao", uniqueConstraints = @UniqueConstraint(columnNames = {
        "ID_Frontend_Usuario", "Nivel_Acesso" }))
public class UsuariosPermisaoAplicacaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "ID_Acesso", nullable = false, unique = true, updatable = false, insertable = false)
    private UUID idAcesso;

    @Column(name = "ID_Frontend_Usuario", nullable = false)
    private UUID idFrontendUsuario;

    @Column(name = "Nivel_Acesso", nullable = false)
    private Integer nivelAcesso;

    @Column(name = "Data_Criacao", nullable = false, updatable = false, insertable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "Data_Alteracao")
    private LocalDateTime dataAlteracao;

}
