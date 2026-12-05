package com.allyson.backend.modules.projetos.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record projetosRequest(

        @NotBlank(message = "O nome do Projeto é obrigatoio") @Size(max = 30, message = "O limite do nome do Projeto é 20 caracteres!") String nomeProjeto,

        @Size(max = 255, message = "O maximo de caracteres é 255!") String descricao,

        @Size(max = 50, message = "O limite do nome do Projeto é 30 caracteres!") String objetivo,

        @NotEmpty(message = "O nível de etapa do ciclo de vida do projeto é requesitado") Integer etapaCicloVida,
        
        Boolean tempoDeterminado,

        LocalDate dataTermino,

        @NotBlank(message = "É preciso o ID do criador") UUID idCriador

) {

}
