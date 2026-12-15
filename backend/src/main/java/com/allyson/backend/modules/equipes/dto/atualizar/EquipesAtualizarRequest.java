package com.allyson.backend.modules.equipes.dto.atualizar;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipesAtualizarRequest(
        
        @NotNull(message = "O frontendId e obrigatorio!") UUID frontendId,

        @NotBlank(message = "O nome da equipe é obrigatório!") @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres") String nomeEquipe,

        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres!") String descricaoEquipe,

        @NotNull(message = "O FrontendID do Criador é exigido!") UUID atualizadorId,

        @NotNull(message = "O responsável é obrigatório!") UUID responsavelId

) {

}
