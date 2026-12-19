package com.allyson.backend.login.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoginResponse(
    String token,
    UUID idSessao,
    LocalDateTime expiraEm
) {}