package com.allyson.backend.modules.registros_acesso.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

import com.allyson.backend.login.dto.LoginResponse;
import com.allyson.backend.modules.registros_acesso.model.RegistrosAcessoModel;
import com.allyson.backend.modules.registros_acesso.repository.RegistrosAcessoRepository;
import com.allyson.backend.modules.usuarios.model.UsuariosModel;

@Service
public class RegistrosAcessoService {

    private final RegistrosAcessoRepository registrosAcessoRepository;

    public RegistrosAcessoService(RegistrosAcessoRepository registrosAcessoRepository) {
        this.registrosAcessoRepository = registrosAcessoRepository;
    }

    public void registrar(
            UsuariosModel usuario,
            LoginResponse loginResponse,
            String enderecoIP,
            String dispositivo) {

        RegistrosAcessoModel registro = new RegistrosAcessoModel();

        registro.setUsuario(usuario);
        registro.setIdTokenSessao(loginResponse.idSessao());
        registro.setHashToken(gerarHash(loginResponse.token()));
        registro.setDataCriacao(LocalDateTime.now());
        registro.setDataTermino(loginResponse.expiraEm());
        registro.setEnderecoIP(enderecoIP);
        registro.setDispositivo(dispositivo);

        registrosAcessoRepository.save(registro);
    }

    private String gerarHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Não foi possível gerar o hash do token.", e);
        }
    }
}
