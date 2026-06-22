package com.project.main.service;

import com.project.main.model.CandidaturaBean;
import com.project.main.repository.CandidaturaRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CandidaturaService {

    private CandidaturaRepository repository = new CandidaturaRepository();

    public void candidatar(CandidaturaBean candidatura) throws Exception {
        if (candidatura.getTrabalho() == null || candidatura.getTrabalho().getId() == null) {
            throw new Exception("É necessário informar a qual trabalho está se candidatando.");
        }
        if (candidatura.getTrabalhador() == null || candidatura.getTrabalhador().getId() == null) {
            throw new Exception("O ID do trabalhador é obrigatório.");
        }
        
        // Define os valores padrões
        candidatura.setDataCandidatura(LocalDate.now());
        if (candidatura.getStatus() == null) {
            candidatura.setStatus("PENDENTE");
        }
        
        repository.candidatar(candidatura);
    }

    public List<CandidaturaBean> listarPorTrabalho(Long trabalhoId) throws Exception {
        if (trabalhoId == null) {
            throw new Exception("ID do trabalho é obrigatório para listar as candidaturas.");
        }
        return repository.listarPorTrabalho(trabalhoId);
    }

    public List<CandidaturaBean> listarMinhasCandidaturas(Long trabalhadorId) throws Exception {
        if (trabalhadorId == null) {
            throw new Exception("ID do trabalhador é obrigatório.");
        }
        return repository.listarPorTrabalhador(trabalhadorId);
    }
}
