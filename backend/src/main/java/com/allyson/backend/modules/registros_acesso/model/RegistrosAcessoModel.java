package com.allyson.backend.modules.registros_acesso.model;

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
@Table(name = "Registro_Acesso")
public class RegistrosAcessoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ID_Token_Sessao", nullable = false, unique = true)
    private UUID idTokenSessao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_Usuario", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_Registro_Acesso_Usuario"))
    private UsuariosModel usuario;

    @Column(name = "Token_Hash", nullable = false, length = 64, updatable = false, unique = true)
    private String hashToken;

    @Column(name = "Data_Criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "Data_Termino", nullable = false, updatable = false)
    private LocalDateTime dataTermino;

    @Column(name = "Data_Revogacao", nullable = true, updatable = true)
    private LocalDateTime dataRevogacao;

    @Column(name = "Ultimo_Acesso", nullable = true, updatable = true)
    private LocalDateTime ultimoAcesso;

    @Column(name = "Endereco_IP", nullable = false, length = 45, updatable = false)
    private String enderecoIP;

    @Column(name = "Dispositivo", nullable = false, length = 500, updatable = false)
    private String dispositivo;

    @PrePersist
    public void prePersist() {
        if (idTokenSessao == null)
            idTokenSessao = UUID.randomUUID();
    }
}
