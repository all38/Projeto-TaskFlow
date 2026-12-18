package com.allyson.backend.modules.registros.service;

import org.springframework.stereotype.Service;

import com.allyson.backend.modules.registros.model.RegistrosModel;
import com.allyson.backend.modules.registros.repository.RegistrosRepository;

// import java.util.UUID;
// import org.slf4j.MDC;

import jakarta.transaction.Transactional;

@Service
public class RegistrosService {

    private RegistrosRepository registrosRepository;

    public RegistrosService(RegistrosRepository registrosRepository) {
        this.registrosRepository = registrosRepository;
    }

    @Transactional
    public void salvar(Integer idUsuario, String entidade, Integer idRegistro, String acao) {

        RegistrosModel registros = new RegistrosModel();

        // String correlacao = MDC.get("idCorrelacao");
        // if (correlacao != null)
        //     registros.setIdCorrelacao(UUID.fromString(correlacao));

        registros.setIdUsuario(idUsuario);
        registros.setEntidade(entidade);
        registros.setIdRegistro(idRegistro);
        registros.setAcao(acao);
        registrosRepository.save(registros);
    }
}
