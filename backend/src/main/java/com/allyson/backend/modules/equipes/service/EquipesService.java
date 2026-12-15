package com.allyson.backend.modules.equipes.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.allyson.backend.modules.equipes.dto.EquipesRequest;
import com.allyson.backend.modules.equipes.dto.EquipesResponse;
import com.allyson.backend.modules.equipes.dto.atualizar.EquipesAtualizarRequest;
import com.allyson.backend.modules.equipes.model.EquipesModel;
import com.allyson.backend.modules.equipes.repository.EquipesRepository;
import com.allyson.backend.modules.usuarios.model.UsuariosModel;
import com.allyson.backend.modules.usuarios.repository.UsuariosRepository;
import com.allyson.backend.modules.usuarios.usuarios_permisao_aplicacao.repository.UsuariosPermisaoAplicacaoRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class EquipesService {

        private final EquipesRepository equipesRepository;
        private final UsuariosRepository usuariosRepository;
        private final UsuariosPermisaoAplicacaoRepository usuariosPermisao;

        public EquipesService(EquipesRepository equipesRepository, UsuariosRepository usuariosRepository,
                        UsuariosPermisaoAplicacaoRepository usuariosPermisao) {
                this.equipesRepository = equipesRepository;
                this.usuariosRepository = usuariosRepository;
                this.usuariosPermisao = usuariosPermisao;
        }

        @Transactional
        public EquipesResponse criar(EquipesRequest request) {

                UsuariosModel criador = usuariosRepository.findByFrontendId(request.responsavelId())
                                .orElseThrow(() -> new EntityNotFoundException("Criador não encontrado"));

                Integer nivelSolicitante = usuariosPermisao.buscarNivelAcessoUsuario(request.criadorId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                                                "Solicitante sem permissão"));

                // nível 1 ou 2 apenas
                if (nivelSolicitante > 2) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                                        "Sem permissão para criar usuários");
                }

                UsuariosModel responsavel = usuariosRepository.findByFrontendId(request.responsavelId())
                                .orElseThrow(() -> new EntityNotFoundException("Responsável não encontrado"));

                EquipesModel equipe = new EquipesModel();
                equipe.setBackendId(UUID.randomUUID().toString());
                equipe.setNomeEquipe(request.nomeEquipe());
                equipe.setDescricaoEquipe(request.descricaoEquipe());
                equipe.setCriador(criador);
                equipe.setResponsavel(responsavel);

                return EquipesResponse.from(equipesRepository.save(equipe));
        }

        @Transactional(readOnly = true)
        public List<EquipesResponse> listar() {
                return equipesRepository.findAllComUsuarios().stream()
                                .map(EquipesResponse::from)
                                .toList();
        }

        @Transactional(readOnly = true)
        public EquipesResponse buscarPorFrontendId(UUID frontendId) {
                return EquipesResponse.from(equipesRepository.findByFrontendId(frontendId)
                                .orElseThrow(() -> new EntityNotFoundException("Equipe não encontrada")));
        }

        @Transactional
        public EquipesResponse atualizar(EquipesAtualizarRequest request) {
                EquipesModel equipe = equipesRepository.findByFrontendId(request.frontendId())
                                .orElseThrow(() -> new EntityNotFoundException("Equipe não encontrada!"));

                UsuariosModel responsavel = usuariosRepository.findByFrontendId(request.responsavelId())
                                .orElseThrow(() -> new EntityNotFoundException("Responsável não encontrado"));

                equipe.setNomeEquipe(request.nomeEquipe());
                equipe.setDescricaoEquipe(request.descricaoEquipe());
                equipe.setResponsavel(responsavel);

                return EquipesResponse.from(equipe); // não precisa de save(): a entidade está gerenciada
        }

        @Transactional
        public void desativar(UUID frontendId) {
                buscarEntidade(frontendId).setAtivo(false);
        }

        private EquipesModel buscarEntidade(UUID frontendId) {
                return equipesRepository.findByFrontendId(frontendId)
                                .orElseThrow(() -> new EntityNotFoundException("Equipe não encontrada"));
        }
}