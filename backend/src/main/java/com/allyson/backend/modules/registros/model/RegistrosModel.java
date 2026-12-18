package com.allyson.backend.modules.registros.model;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "Registros")
public class RegistrosModel {
    /*
     * 
     * CREATE TABLE Registros (
     * ID BIGINT IDENTITY(1,1) PRIMARY KEY,
     * ID_Correlacao UNIQUEIDENTIFIER NOT NULL,
     * ID_Usuario INT,
     * Entidade VARCHAR(50) NOT NULL,
     * ID_Registro INT NOT NULL,
     * Acao VARCHAR(20) NOT NULL,
     * Data_Criacao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
     * CONSTRAINT FK_Registros_Usuarios FOREIGN KEY (ID_Usuario) REFERENCES Usuarios
     * (ID)
     * );
     * 
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ID_Correlacao")
    private UUID idCorrelacao;

    @Column(name = "ID_Usuario", nullable = true)
    private Integer idUsuario;

    @Column(name = "Entidade", nullable = false, length = 50)
    private String entidade;

    @Column(name = "ID_Registro", nullable = false)
    private Integer idRegistro;

    @Column(name = "Acao", nullable = false)
    private String acao;

    @Column(name = "Data_Criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @PrePersist
    void antesDeSalvar() {
        if (idCorrelacao == null)
            idCorrelacao = UUID.randomUUID();
        if (dataCriacao == null)
            dataCriacao = LocalDateTime.now();
    }

}
