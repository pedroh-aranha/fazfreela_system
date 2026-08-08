package com.project.main.service;

import com.project.main.model.CandidaturaBean;
import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.CandidaturaRepository;
import java.time.LocalDate;
import java.util.List;

import com.project.main.repository.TrabalhoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CandidaturaService {

    private CandidaturaRepository repository = new CandidaturaRepository();
    private MatchService matchService = new MatchService();
    private TrabalhoRepository trabalhoRepository = new TrabalhoRepository();
    private com.project.main.repository.UserRepository userRepository = new com.project.main.repository.UserRepository();

    public void candidatar(CandidaturaBean candidatura) {
        if (candidatura.getTrabalho() == null || candidatura.getTrabalho().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "É necessário informar a qual trabalho está se candidatando.");
        }
        if (candidatura.getTrabalhador() == null || candidatura.getTrabalhador().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID do trabalhador é obrigatório.");
        }

        TrabalhoBean trabalho = candidatura.getTrabalho();
        UsuarioBean trabalhador = candidatura.getTrabalhador();

        if (trabalho.getContratante() != null && trabalho.getContratante().getId().equals(trabalhador.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Voce nao pode se candidatar ao seu proprio anuncio.");
        }
        
        if (!"ABERTO".equals(trabalho.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este anuncio nao esta mais recebendo candidaturas.");
        }

        if (repository.existeCandidatura(trabalho.getId(), trabalhador.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Você já se candidatou a este serviço.");
        }

        // Define os valores padrões
        candidatura.setDataCandidatura(LocalDate.now());
        if (candidatura.getStatus() == null) {
            candidatura.setStatus("PENDENTE");
        }

        repository.candidatar(candidatura);
    }

    public List<CandidaturaBean> listarPorTrabalho(Long trabalhoId) {
        List<CandidaturaBean> candidaturas = repository.listarPorTrabalho(trabalhoId);
        TrabalhoBean trabalhoCompleto = trabalhoRepository.buscarPorId(trabalhoId);
        
        for (CandidaturaBean c : candidaturas) {
            UsuarioBean trabalhadorCompleto = userRepository.buscarPorId(c.getTrabalhador().getId());
            c.setTrabalhador(trabalhadorCompleto);
            
            if (trabalhoCompleto != null && trabalhadorCompleto != null) {
                double score = matchService.calcularScoreMatch(trabalhadorCompleto, trabalhoCompleto);
                c.setMatchScore(score);
            } else {
                c.setMatchScore(0.0);
            }
        }
        
        // Order by matchScore descending
        candidaturas.sort((c1, c2) -> Double.compare(c2.getMatchScore(), c1.getMatchScore()));
        
        return candidaturas;
    }

    public List<CandidaturaBean> listarMinhasCandidaturas(Long trabalhadorId) {
        return repository.listarPorTrabalhador(trabalhadorId);
    }

    public void aprovarCandidatura(Long candidaturaId, Long trabalhoId) {
        TrabalhoBean trabalho = trabalhoRepository.buscarPorId(trabalhoId);
        int vagasTotal = (trabalho != null && trabalho.getVagas() != null) ? trabalho.getVagas() : 1;
        int aprovados = repository.contarAprovados(trabalhoId);
        if (aprovados >= vagasTotal) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Todas as vagas para este serviço já foram preenchidas.");
        }

        repository.aprovarCandidatura(candidaturaId);

        int novosAprovados = repository.contarAprovados(trabalhoId);
        if (novosAprovados >= vagasTotal) {
            repository.rejeitarPendentesPorTrabalho(trabalhoId);
            trabalhoRepository.atualizarStatus(trabalhoId, "EM_ANDAMENTO");
        }
    }

    public void concluirCandidaturaAprovada(Long trabalhoId) {
        repository.concluirCandidaturaAprovada(trabalhoId);
    }

    public void deletar(Long id, Long userDoTokenId) {
        CandidaturaBean candidatura = repository.buscarPorId(id);
        if (candidatura == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada.");
        }
        if (!candidatura.getTrabalhador().getId().equals(userDoTokenId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para cancelar esta candidatura.");
        }
        if ("APROVADO".equals(candidatura.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Você já foi aprovado neste trabalho. Para desistir, use o endpoint de desistência do trabalho.");
        }
        if ("CONCLUIDO".equals(candidatura.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível cancelar uma candidatura de um trabalho já concluído.");
        }
        if ("REJEITADO".equals(candidatura.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta candidatura já foi rejeitada.");
        }
        
        TrabalhoBean trabalho = trabalhoRepository.buscarPorId(candidatura.getTrabalho().getId());
        if (trabalho != null && trabalho.getDataServico() != null) {
            java.time.LocalDateTime agora = java.time.LocalDateTime.now();
            if (agora.isBefore(trabalho.getDataServico())) {
                java.time.LocalDateTime limite = trabalho.getDataServico().minusDays(2);
                if (agora.isAfter(limite)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A candidatura não pode ser cancelada com menos de 2 dias de antecedência do serviço.");
                }
            }
        }

        repository.deletar(id);
    }
}
