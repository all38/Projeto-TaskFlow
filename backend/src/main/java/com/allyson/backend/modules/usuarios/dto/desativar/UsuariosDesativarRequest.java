package com.allyson.backend.modules.usuarios.dto.desativar;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record UsuariosDesativarRequest(

        @NotNull(message = "O ID do solicitante é necessário!") UUID frontendIdSolicitante,
        @NotNull(message = "O ID do Usuário para desativar é necessário!") UUID frontendIdDesativar

) {

}