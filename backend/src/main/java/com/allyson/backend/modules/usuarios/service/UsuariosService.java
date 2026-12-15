package com.allyson.backend.modules.usuarios.service;

import com.allyson.backend.modules.equipes_usuarios.repository.EquipesUsuariosRepository;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allyson.backend.login.service.JwtService;
import com.allyson.backend.modules.usuarios.dto.UsuariosRequest;
import com.allyson.backend.modules.usuarios.dto.UsuariosResponse;
import com.allyson.backend.modules.usuarios.model.UsuariosModel;
import com.allyson.backend.modules.usuarios.repository.UsuariosRepository;
import com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.model.UsuariosPermisaoAplicacaoModel;
import com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.repository.UsuariosPermisaoAplicacaoRepository;

@Service
public class UsuariosService {

    private final UsuariosRepository repository;
    private final UsuariosPermisaoAplicacaoRepository repositoryPermisao;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuariosService(UsuariosRepository repository, UsuariosPermisaoAplicacaoRepository repositoryPermisao,
            PasswordEncoder passwordEncoder, JwtService jwtService,
            EquipesUsuariosRepository equipesUsuariosRepository) {
        this.repository = repository;
        this.repositoryPermisao = repositoryPermisao;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuariosResponse criar(UsuariosRequest req, UUID idSolicitante) {
        String email = req.email().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já cadastrado");
        }

        boolean primeiroUsuario = repositoryPermisao.count() == 0;
        int nivelConcedido;

        if (primeiroUsuario) {
            nivelConcedido = 1; // Administrador
        } else {
            // 1) precisa estar autenticado (solicitante vem do token)
            if (idSolicitante == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Token ausente, inválido ou expirado");
            }

            // 2) precisa informar o nível desejado
            if (req.nivelAcesso() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "nivelAcesso é obrigatório");
            }

            // 3) o solicitante precisa ter permissão cadastrada
            Integer nivelSolicitante = repositoryPermisao.buscarNivelAcessoUsuario(idSolicitante)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "Solicitante sem permissão"));

            // 4) nível 1 ou 2 apenas
            if (nivelSolicitante > 2) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Sem permissão para criar usuários");
            }

            // 5) nível válido (1 a 6, conforme sua tabela)
            if (req.nivelAcesso() < 1 || req.nivelAcesso() > 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Nível de acesso inválido");
            }

            // 6) não pode conceder nível acima do próprio (ex.: Gerente criando
            // Administrador)
            if (req.nivelAcesso() < nivelSolicitante) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Não é possível conceder um nível superior ao seu");
            }

            nivelConcedido = req.nivelAcesso();
        }

        UsuariosModel conta = new UsuariosModel();
        conta.setNome(req.nome().trim());
        conta.setEmail(email);
        conta.setSenhaHash(passwordEncoder.encode(req.senha()));
        conta.setBackendId(UUID.randomUUID().toString());
        repository.saveAndFlush(conta);

        UsuariosPermisaoAplicacaoModel permissao = new UsuariosPermisaoAplicacaoModel();
        permissao.setIdFrontendUsuario(conta.getFrontendId());
        permissao.setNivelAcesso(nivelConcedido);
        repositoryPermisao.save(permissao);

        return UsuariosResponse.from(conta);
    }

    @Transactional
    public UsuariosResponse desativar(UUID frontendIdSolicitante, UUID frontendIdDesativar) {

        if (frontendIdSolicitante.equals(frontendIdDesativar)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível desativar o próprio usuário");
        }

        Integer nivelSolicitante = repositoryPermisao.buscarNivelAcessoUsuario(frontendIdSolicitante)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Solicitante sem permissão"));

        if (nivelSolicitante > 2) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Nível de acesso insuficiente");
        }

        UsuariosModel usuarioDesativar = repository.findByFrontendId(frontendIdDesativar)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Usuário para desativar não encontrado"));

        usuarioDesativar.setAtivo(false);
        return UsuariosResponse.from(usuarioDesativar);
    }

    public List<UsuariosResponse> listar() {
        return repository.findAll().stream()
                .map(UsuariosResponse::from)
                .toList();
    }

    public UsuariosResponse buscar(UUID frontendId) {
        return repository.findByFrontendId(frontendId)
                .map(UsuariosResponse::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    public String login(String emailInformado, String senha) {
        String email = emailInformado.trim().toLowerCase();

        UsuariosModel usuario = repository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        return jwtService.gerar(usuario.getFrontendId(), usuario.getEmail());
    }
}