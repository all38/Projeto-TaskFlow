package com.allyson.backend.modules.usuarios.service;

import com.allyson.backend.modules.equipes_usuarios.repository.EquipesUsuariosRepository;
import com.allyson.backend.modules.registros.config.Acoes;
import com.allyson.backend.modules.registros.config.Tabelas;
import com.allyson.backend.modules.registros.service.RegistrosService;
import com.allyson.backend.modules.registros_acesso.service.RegistrosAcessoService;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allyson.backend.jwt.service.JwtService;
import com.allyson.backend.login.dto.LoginResponse;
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
    private final RegistrosService registros;
    private final RegistrosAcessoService registrosAcessoService;

    public UsuariosService(UsuariosRepository repository, UsuariosPermisaoAplicacaoRepository repositoryPermisao,
            PasswordEncoder passwordEncoder, JwtService jwtService,
            EquipesUsuariosRepository equipesUsuariosRepository,
            RegistrosService registros,
            RegistrosAcessoService registrosAcessoService) {
        this.repository = repository;
        this.repositoryPermisao = repositoryPermisao;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.registros = registros;
        this.registrosAcessoService = registrosAcessoService;
    }

    public LoginResponse login(String emailInformado, String senha, String ip, String dispositivo) {
        String email = emailInformado.trim().toLowerCase();

        UsuariosModel usuario = repository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        LoginResponse resposta = jwtService.gerar(usuario.getFrontendId(), usuario.getEmail());
        registrosAcessoService.registrar(usuario, resposta, ip, dispositivo);
        return resposta;
    }

    @Transactional
    public UsuariosResponse criar(UUID idUsuarioCriador, UsuariosRequest request) {
        String email = request.email().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já cadastrado");
        }

        boolean primeiroUsuario = repositoryPermisao.count() == 0;
        int nivelConcedido;

        if (primeiroUsuario) {
            nivelConcedido = 1; // Administrador
        } else {
            // 1) precisa estar autenticado
            if (idUsuarioCriador == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Token ausente, inválido ou expirado");
            }

            // 2) precisa informar o nível desejado
            if (request.nivelAcesso() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "nivelAcesso é obrigatório");
            }

            // 3) o solicitante precisa ter permissão cadastrada
            Integer nivelSolicitante = repositoryPermisao.buscarNivelAcessoUsuario(idUsuarioCriador)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "Solicitante sem permissão"));

            // 4) nível 1 ou 2 apenas
            if (nivelSolicitante > 2) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Sem permissão para criar usuários");
            }

            // 5) nível válido (1 a 6, conforme sua tabela)
            if (request.nivelAcesso() < 1 || request.nivelAcesso() > 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Nível de acesso inválido");
            }

            // 6) não pode conceder nível acima do próprio (ex.: Gerente criando
            // Administrador)
            if (request.nivelAcesso() < nivelSolicitante) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Não é possível conceder um nível superior ao seu");
            }

            nivelConcedido = request.nivelAcesso();
        }

        UsuariosModel conta = new UsuariosModel();
        conta.setNome(request.nome().trim());
        conta.setEmail(email);
        conta.setSenhaHash(passwordEncoder.encode(request.senha()));
        conta.setBackendId(UUID.randomUUID().toString());
        repository.saveAndFlush(conta);

        UsuariosPermisaoAplicacaoModel permissao = new UsuariosPermisaoAplicacaoModel();
        permissao.setIdFrontendUsuario(conta.getFrontendId());
        permissao.setNivelAcesso(nivelConcedido);
        repositoryPermisao.save(permissao);

        Integer idAutor = primeiroUsuario
                ? conta.getId()
                : repository.findByFrontendId(idUsuarioCriador)
                        .map(usuario -> usuario.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                                "Usuário criador não encontrado"));

        registros.salvar(idAutor, Tabelas.Registros.toString(), conta.getId(), Acoes.CRIAR.name());

        return UsuariosResponse.from(conta);
    }

    @Transactional
    public UsuariosResponse desativar(UUID frontendidUsuarioCriador, UUID frontendIdDesativar) {

        if (frontendidUsuarioCriador.equals(frontendIdDesativar)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível desativar o próprio usuário");
        }

        Integer nivelSolicitante = repositoryPermisao.buscarNivelAcessoUsuario(frontendidUsuarioCriador)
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
}