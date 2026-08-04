package com.project.main.service;

import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.CandidaturaRepository;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class MatchService {

    private CandidaturaRepository candidaturaRepository = new CandidaturaRepository();

    /**
     * Calcula a pontuação de afinidade (0 a 100) entre um freelancer e uma vaga.
     * Fórmula do TCC: Score_Match = (Skills * 0.30) + (Orçamento * 0.20) + (Histórico * 0.20) + (Reputação * 0.10) + (Disponibilidade * 0.10) + (Localização * 0.10)
     */
    public double calcularScoreMatch(UsuarioBean freelancer, TrabalhoBean vaga) {

        // 1. Skills (30% do peso)
        double scoreSkills = calcularScoreSkills(freelancer.getHabilidades(), vaga.getHabilidadesExigidas());

        // 2. Orçamento (20% do peso)
        double scoreOrcamento = calcularScoreOrcamento(freelancer.getPretensaoValorHora(), vaga.getValor(), vaga.getHorasJornada());

        // 3. Histórico (20% do peso)
        // Ponto de partida: 50 pts para novatos. Cada projeto concluído soma 10 pts, máximo de 100 pts (5+ projetos).
        int projetosConcluidos = candidaturaRepository.contarProjetosConcluidos(freelancer.getId());
        double scoreHistorico = Math.min(50.0 + projetosConcluidos * 10.0, 100.0);

        // 4. Reputação (10% do peso)
        double scoreReputacao = calcularScoreReputacao(freelancer.getNotaMedia());

        // 5. Disponibilidade (10% do peso)
        // Assumido 100 pts: quem se candidatou declara ter disponibilidade.
        double scoreDisponibilidade = 100.0;

        // 6. Localização (10% do peso)
        double scoreLocalizacao = calcularScoreLocalizacao(freelancer.getCidade(), freelancer.getEstado(), vaga.getCidade(), vaga.getEstado());

        // Aplicação da Fórmula (Pesos)
        double scoreFinal = (scoreSkills * 0.30)
                          + (scoreOrcamento * 0.20)
                          + (scoreHistorico * 0.20)
                          + (scoreReputacao * 0.10)
                          + (scoreDisponibilidade * 0.10)
                          + (scoreLocalizacao * 0.10);

        // Arredonda para 2 casas decimais
        return Math.round(scoreFinal * 100.0) / 100.0;
    }

    /**
     * Normaliza uma skill para comparação: lowercase e remove espaços internos.
     * Ex: "Node.js" → "node.js" | "Java Script" → "javascript" | "UI/UX" → "ui/ux"
     */
    private String normalizarSkill(String skill) {
        return skill.trim().toLowerCase().replaceAll("\\s+", "");
    }

    private double calcularScoreSkills(String habilidadesProfissional, String habilidadesVaga) {
        if (habilidadesVaga == null || habilidadesVaga.trim().isEmpty()) return 100.0;
        if (habilidadesProfissional == null || habilidadesProfissional.trim().isEmpty()) return 0.0;

        List<String> exigidas = Arrays.stream(habilidadesVaga.split(","))
                                      .map(this::normalizarSkill)
                                      .filter(s -> !s.isEmpty())
                                      .collect(Collectors.toList());

        List<String> queOProfissionalTem = Arrays.stream(habilidadesProfissional.split(","))
                                                 .map(this::normalizarSkill)
                                                 .filter(s -> !s.isEmpty())
                                                 .collect(Collectors.toList());

        if (exigidas.isEmpty()) return 100.0;

        long matches = exigidas.stream().filter(queOProfissionalTem::contains).count();

        // Proporção de acertos de skills em relação ao total exigido
        return ((double) matches / exigidas.size()) * 100.0;
    }

    private double calcularScoreOrcamento(BigDecimal pretensao, BigDecimal valorTotalVaga, Integer horas) {
        if (pretensao == null || pretensao.doubleValue() <= 0) return 100.0;
        if (valorTotalVaga == null || horas == null || horas <= 0) return 0.0;

        double valorHoraDaVaga = valorTotalVaga.doubleValue() / horas;
        double valorPretendido = pretensao.doubleValue();

        if (valorHoraDaVaga >= valorPretendido) {
            return 100.0; // A vaga paga mais ou igual ao que ele quer
        } else {
            // Penalidade proporcional. Se ele quer 100 e a vaga paga 50, score é 50.
            return (valorHoraDaVaga / valorPretendido) * 100.0;
        }
    }

    private double calcularScoreReputacao(Double notaMedia) {
        if (notaMedia == null || notaMedia <= 0) {
            return 60.0; // Ponto de partida neutro para novos usuários sem nota
        }
        // Nota é de 0 a 5. Multiplicar por 20 transforma em 0 a 100.
        return notaMedia * 20.0;
    }

    private double calcularScoreLocalizacao(String freelaCidade, String freelaEstado, String vagaCidade, String vagaEstado) {
        // Se a vaga ou freelancer não tiverem localização (ex: vaga 100% remota sem cidade definida), damos 100%
        if (vagaCidade == null || vagaEstado == null || vagaCidade.trim().isEmpty() || vagaEstado.trim().isEmpty()) {
            return 100.0;
        }
        if (freelaCidade == null || freelaEstado == null || freelaCidade.trim().isEmpty() || freelaEstado.trim().isEmpty()) {
            return 50.0; // Meio termo se o freelancer não informou
        }

        boolean mesmoEstado = freelaEstado.equalsIgnoreCase(vagaEstado);
        boolean mesmaCidade = freelaCidade.equalsIgnoreCase(vagaCidade);

        if (mesmoEstado && mesmaCidade) {
            return 100.0;
        } else if (mesmoEstado) {
            return 50.0;
        }
        return 0.0;
    }
}
