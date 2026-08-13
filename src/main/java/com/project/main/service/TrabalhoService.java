package com.project.main.service;

import com.project.main.model.TrabalhoBean;
import com.project.main.repository.CandidaturaRepository;
import com.project.main.repository.TrabalhoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TrabalhoService {

    private final TrabalhoRepository repository = new TrabalhoRepository();
    private final CandidaturaRepository candidaturaRepository = new CandidaturaRepository();
    private final com.project.main.repository.UserRepository userRepository = new com.project.main.repository.UserRepository();
    private final NotificacaoService notificacaoService = new NotificacaoService();

    private void validarAnomalias(TrabalhoBean trabalho) {
        // 1. Escopo Genérico
        if (trabalho.getTitulo() == null || trabalho.getTitulo().trim().length() < 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título é muito genérico. Forneça pelo menos 10 caracteres.");
        }
        if (trabalho.getDescricao() == null || trabalho.getDescricao().trim().length() < 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O escopo do anúncio é muito genérico. Forneça uma descrição mais detalhada (mínimo 30 caracteres).");
        }

        // 2. Desvio Orçamentário Extremo
        if (trabalho.getValor() != null && trabalho.getHorasJornada() != null && trabalho.getHorasJornada() > 0) {
            double valorHora = trabalho.getValor().doubleValue() / trabalho.getHorasJornada();
            if (valorHora < 5.0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O orçamento proposto é irreal para a quantidade de horas (menor que R$ 5/h). Risco de fraude ou exploração.");
            }
            if (valorHora > 1000.0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O orçamento excede os limites de segurança da plataforma (maior que R$ 1000/h). Risco orçamentário extremo.");
            }
        }

        // 3. Cliente Suspeito
        if (trabalho.getContratante() != null && trabalho.getContratante().getId() != null) {
            com.project.main.model.UsuarioBean contratante = userRepository.buscarPorId(trabalho.getContratante().getId());
            if (contratante != null && contratante.getNotaMedia() != null && contratante.getNotaMedia() > 0 && contratante.getNotaMedia() < 2.0) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Detecção de Anomalia: Conta restrita por baixa reputação (nota inferior a 2.0). Não é possível publicar novos anúncios.");
            }
        }
        
        validarHabilidadesDuplicadas(trabalho.getHabilidadesExigidas());
    }
    
    private void validarHabilidadesDuplicadas(String habilidades) {
        if (habilidades == null || habilidades.isBlank()) {
            return;
        }
        String[] habs = habilidades.split(",");
        java.util.Set<String> set = new java.util.HashSet<>();
        for (String h : habs) {
            String clean = h.trim().toLowerCase();
            if (!clean.isEmpty()) {
                if (!set.add(clean)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A habilidade '" + h.trim() + "' foi inserida mais de uma vez. Não é permitido adicionar habilidades duplicadas.");
                }
            }
        }
    }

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
        if (trabalho.getVagas() == null || trabalho.getVagas() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de vagas (pessoas necessárias) é obrigatória e deve ser no mínimo 1.");
        }
        if (trabalho.getDataServico() != null && trabalho.getDataServico().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data do serviço não pode ser no passado.");
        }
        if (trabalho.getHorasJornada() == null || trabalho.getHorasJornada() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de horas da jornada é obrigatória e deve ser maior que zero.");
        }


        if (trabalho.getStatus() == null || trabalho.getStatus().isBlank()) {
            trabalho.setStatus("ABERTO");
        }

        validarAnomalias(trabalho);
        repository.criar(trabalho);
    }

    public List<TrabalhoBean> listar() {
        return repository.listar();
    }

    /**
     * Lista apenas trabalhos ABERTOS que NÃO pertencem ao usuário informado.
     * Usado para evitar que o criador do anúncio veja o próprio trabalho na lista pública.
     */
    public List<TrabalhoBean> listarParaOutros(Long contratanteIdExcluir) {
        return repository.listar().stream()
                .filter(t -> t.getContratante() == null
                          || t.getContratante().getId() == null
                          || !t.getContratante().getId().equals(contratanteIdExcluir))
                .toList();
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
        if (novo.getVagas() == null || novo.getVagas() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de vagas (pessoas necessárias) é obrigatória e deve ser no mínimo 1.");
        }
        if (novo.getHorasJornada() == null || novo.getHorasJornada() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de horas da jornada é obrigatória e deve ser maior que zero.");
        }


        TrabalhoBean existente = buscarPorId(id);
        if (!existente.getContratante().getId().equals(userDoTokenId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para editar este anúncio.");
        }

        novo.setId(id);
        novo.setContratante(existente.getContratante());
        if (novo.getStatus() == null || novo.getStatus().isBlank()) {
            novo.setStatus(existente.getStatus());
        }
        validarAnomalias(novo);
        repository.editar(novo);

        // Notifica candidatos interessados sobre a alteração
        notificacaoService.notificarEdicaoTrabalho(id, novo.getTitulo());
    }

    public void deletar(Long id, Long userDoTokenId) {
        TrabalhoBean trabalho = buscarPorId(id);

        if (!trabalho.getContratante().getId().equals(userDoTokenId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para excluir este trabalho.");
        }

        if ("EM_ANDAMENTO".equals(trabalho.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível excluir um trabalho que está em andamento. Solicite a desistência primeiro.");
        }

        if (trabalho.getDataServico() != null) {
            LocalDateTime agora = LocalDateTime.now();
            if (agora.isBefore(trabalho.getDataServico())) {
                LocalDateTime dataLimiteParaDeletar = trabalho.getDataServico().minusDays(2);
                if (agora.isAfter(dataLimiteParaDeletar)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O serviço só pode ser deletado com pelo menos 2 dias de antecedência.");
                }
            }
        }

        repository.deletar(id);
    }

    public void atualizarStatus(Long trabalhoId, String novoStatus) {
        TrabalhoBean trabalho = buscarPorId(trabalhoId);
        String statusAtual = trabalho.getStatus();

        // Regra: EM_ANDAMENTO não pode voltar para ABERTO
        if ("EM_ANDAMENTO".equals(statusAtual) && "ABERTO".equals(novoStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Um trabalho em andamento não pode voltar para o status ABERTO.");
        }

        // Regra: CONCLUIDO não pode mudar de status
        if ("CONCLUIDO".equals(statusAtual)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Um trabalho concluído não pode ter seu status alterado.");
        }

        // Transições válidas: ABERTO → EM_ANDAMENTO, EM_ANDAMENTO → CONCLUIDO
        repository.atualizarStatus(trabalhoId, novoStatus);
    }

    public void desistirDoTrabalho(Long trabalhoId, Long userDoTokenId) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "A pessoa aprovada não pode desistir do trabalho. Um trabalho em andamento não pode voltar para o status ABERTO.");
    }
}
