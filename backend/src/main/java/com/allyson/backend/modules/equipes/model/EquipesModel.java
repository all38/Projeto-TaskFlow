package com.allyson.backend.modules.equipes.model;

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
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "Equipes")
public class EquipesModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "ID_Frontend", nullable = false, unique = true, updatable = false)
    private UUID frontendId;

    @Column(name = "ID_Backend", nullable = false, length = 255)
    private String backendId;

    @Column(name = "Nome_Equipe", nullable = false, length = 50)
    private String nomeEquipe;

    @Column(name = "Descricao_Equipe", length = 200)
    private String descricaoEquipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_Criador", nullable = false, foreignKey = @ForeignKey(name = "FK_Equipes_Usuarios_Criador"))
    private UsuariosModel criador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_Responsavel", nullable = false, foreignKey = @ForeignKey(name = "FK_Equipes_Usuarios_Responsavel"))
    private UsuariosModel responsavel;

    @Column(name = "Data_Criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "Data_Alteracao", nullable = true, updatable = true)
    private LocalDateTime dataAlteracao;

    @Column(name = "Ativo", nullable = false)
    private boolean ativo = true;

    public EquipesModel() {
    }

    @PrePersist
    void prePersist() {
        if (frontendId == null) {
            frontendId = UUID.randomUUID();
        }
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
    }
}