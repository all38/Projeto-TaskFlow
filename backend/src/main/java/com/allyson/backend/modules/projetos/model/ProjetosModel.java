package com.allyson.backend.modules.projetos.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.allyson.backend.modules.usuarios.model.UsuariosModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Projetos")
@Getter
@Setter
@NoArgsConstructor
public class ProjetosModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "ID_Frontend", nullable = false, unique = true, updatable = false)
    private UUID frontendId;

    @Column(name = "ID_Backend", nullable = false, length = 255)
    private String backendId;

    // DADOS DO PROJETO
    @Column(name = "Nome_Projeto", nullable = false, unique = true, length = 30)
    private String nomeProjeto;

    @Column(name = "Descricao", length = 255)
    private String descricao;

    @Column(name = "Objetivo", length = 50)
    private String objetivo;

    // @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn(name = "Etapa_Ciclo_Vida", nullable = false, foreignKey =
    // @ForeignKey(name = "FK_Projetos_CicloVidaProjetos"))
    // private Integer etapaCicloVida;

    @Column(name = "Etapa_Ciclo_Vida", nullable = false)
    private Integer etapaCicloVida;

    @Column(name = "Tempo_Determinado", nullable = false)
    private boolean tempoDeterminado = true;

    @Column(name = "Ativo", nullable = false)
    private boolean ativo = true;

    @Column(name = "Data_Criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "Data_Termino")
    private LocalDateTime dataTermino;

    // INFORMATIVO
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_Criador", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_Projetos_Usuarios_Criador"))
    private UsuariosModel criador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_Responsavel", nullable = false, foreignKey = @ForeignKey(name = "FK_Projetos_Usuarios_Responsavel"))
    private UsuariosModel responsavel;

    @PrePersist
    void antesDeSalvar() {
        if (frontendId == null)
            frontendId = UUID.randomUUID();
        if (dataCriacao == null)
            dataCriacao = LocalDateTime.now();
    }
}