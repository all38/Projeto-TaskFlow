package com.allyson.backend.login.controller;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.allyson.backend.login.dto.LoginRequest;
import com.allyson.backend.login.dto.LoginResponse;
import com.allyson.backend.modules.usuarios.dto.UsuariosResponse;
import com.allyson.backend.modules.usuarios.service.UsuariosService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuariosService service;

    public AuthController(UsuariosService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest req) {
        return new LoginResponse(service.login(req.email(), req.senha()));
    }

    @GetMapping("/me")
    public UsuariosResponse eu(@AuthenticationPrincipal UUID frontendId) {
        return service.buscar(frontendId);
    }
}