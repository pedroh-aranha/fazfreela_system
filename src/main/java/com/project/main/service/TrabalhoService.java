package com.project.main.service;

import com.project.main.model.TrabalhoBean;
import com.project.main.repository.TrabalhoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TrabalhoService {

    private TrabalhoRepository repository = new TrabalhoRepository();

    public void criar(TrabalhoBean trabalho) {
        if (trabalho.getTitulo() == null || trabalho.getTitulo().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título do trabalho é obrigatório.");
        }
        if (trabalho.getContratante() == null || trabalho.getContratante().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O trabalho precisa estar vinculado a um contratante (usuário).");
        }
        if (trabalho.getValor() == null || trabalho.getValor().doubleValue() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O valor deve ser maior que zero.");
        }
        if (trabalho.getDataServico() != null && trabalho.getDataServico().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data do serviço não pode ser no passado.");
        }
        if (trabalho.getHorasJornada() == null || trabalho.getHorasJornada() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de horas da jornada é obrigatória e deve ser maior que zero.");
        }
        if (trabalho.getHabilidadesExigidas() == null || trabalho.getHabilidadesExigidas().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As habilidades exigidas para a vaga são obrigatórias.");
        }

        repository.criar(trabalho);
    }

    public List<TrabalhoBean> listar() {
        return repository.listar();
    }

    public List<TrabalhoBean> listarMeusTrabalhos(Long idContratante) {
        return repository.listarPorContratante(idContratante);
    }

    public TrabalhoBean buscarPorId(Long id) {
        TrabalhoBean trabalho = repository.buscarPorId(id);
        if (trabalho == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Trabalho não encontrado.");
        }
        return trabalho;
    }

    public void editar(Long id, TrabalhoBean novo, Long userDoTokenId) {
        if (novo.getHorasJornada() == null || novo.getHorasJornada() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de horas da jornada é obrigatória e deve ser maior que zero.");
        }
        if (novo.getHabilidadesExigidas() == null || novo.getHabilidadesExigidas().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As habilidades exigidas para a vaga são obrigatórias.");
        }

        TrabalhoBean existente = buscarPorId(id);
        if (!existente.getContratante().getId().equals(userDoTokenId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para editar este anúncio.");
        }

        novo.setId(id);
        novo.setContratante(existente.getContratante());
        repository.editar(novo);
    }

    public void deletar(Long id) {
        TrabalhoBean trabalho = buscarPorId(id);

        if (trabalho.getDataServico() != null) {
            LocalDateTime dataLimiteParaDeletar = trabalho.getDataServico().minusDays(2);
            if (LocalDateTime.now().isAfter(dataLimiteParaDeletar)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O serviço só pode ser deletado com pelo menos 2 dias de antecedência.");
            }
        }

        repository.deletar(id);
    }

    public void atualizarStatus(Long trabalhoId, String novoStatus) {
        repository.atualizarStatus(trabalhoId, novoStatus);
    }
}
