package com.project.main.repository;

import com.project.main.model.CandidaturaBean;
import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class CandidaturaRepository {

    // Método para o trabalhador se candidatar a uma vaga (faz freela)
    public void candidatar(CandidaturaBean candidatura) {
        String sql = "INSERT INTO candidatura (trabalho_id, trabalhador_id, data_candidatura, status) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, candidatura.getTrabalho().getId());
            stmt.setLong(2, candidatura.getTrabalhador().getId());
            stmt.setDate(3, Date.valueOf(candidatura.getDataCandidatura()));
            stmt.setString(4, candidatura.getStatus());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao criar candidatura: " + e.getMessage(), e);
        }
    }

    public CandidaturaBean buscarPorId(Long id) {
        String sql = "SELECT * FROM candidatura WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                CandidaturaBean c = new CandidaturaBean();
                c.setId(rs.getLong("id"));
                c.setStatus(rs.getString("status"));
                if (rs.getDate("data_candidatura") != null) {
                    c.setDataCandidatura(rs.getDate("data_candidatura").toLocalDate());
                }
                TrabalhoBean trabalho = new TrabalhoBean();
                trabalho.setId(rs.getLong("trabalho_id"));
                c.setTrabalho(trabalho);
                UsuarioBean trabalhador = new UsuarioBean();
                trabalhador.setId(rs.getLong("trabalhador_id"));
                c.setTrabalhador(trabalhador);
                return c;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar candidatura: " + e.getMessage(), e);
        }
    }

    // Método para o contratante ver quem se candidatou na sua vaga
    public List<CandidaturaBean> listarPorTrabalho(Long trabalhoId) {
        List<CandidaturaBean> candidaturas = new ArrayList<>();
        String sql = "SELECT * FROM candidatura WHERE trabalho_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CandidaturaBean c = new CandidaturaBean();
                c.setId(rs.getLong("id"));
                
                if (rs.getDate("data_candidatura") != null) {
                    c.setDataCandidatura(rs.getDate("data_candidatura").toLocalDate());
                }
                c.setStatus(rs.getString("status"));
                
                TrabalhoBean trabalho = new TrabalhoBean();
                trabalho.setId(rs.getLong("trabalho_id"));
                c.setTrabalho(trabalho);
                
                UsuarioBean trabalhador = new UsuarioBean();
                trabalhador.setId(rs.getLong("trabalhador_id"));
                c.setTrabalhador(trabalhador);
                
                candidaturas.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar candidaturas: " + e.getMessage(), e);
        }
        return candidaturas;
    }

    // Método para o trabalhador ver as vagas nas quais se candidatou
    public List<CandidaturaBean> listarPorTrabalhador(Long trabalhadorId) {
        List<CandidaturaBean> candidaturas = new ArrayList<>();
        // Faz JOIN com trabalho para buscar o titulo, valor e data do serviço também
        String sql = "SELECT c.*, t.titulo, t.valor, t.cidade, t.estado, t.endereco, t.data_servico " +
                     "FROM candidatura c " +
                     "JOIN trabalho t ON c.trabalho_id = t.id " +
                     "WHERE c.trabalhador_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhadorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                CandidaturaBean c = new CandidaturaBean();
                c.setId(rs.getLong("id"));
                
                if (rs.getDate("data_candidatura") != null) {
                    c.setDataCandidatura(rs.getDate("data_candidatura").toLocalDate());
                }
                c.setStatus(rs.getString("status"));
                
                TrabalhoBean trabalho = new TrabalhoBean();
                trabalho.setId(rs.getLong("trabalho_id"));
                trabalho.setTitulo(rs.getString("titulo"));
                trabalho.setValor(rs.getBigDecimal("valor"));
                trabalho.setCidade(rs.getString("cidade"));
                trabalho.setEstado(rs.getString("estado"));
                trabalho.setEndereco(rs.getString("endereco"));
                if (rs.getTimestamp("data_servico") != null) {
                    trabalho.setDataServico(rs.getTimestamp("data_servico").toLocalDateTime());
                }
                c.setTrabalho(trabalho);
                
                UsuarioBean trabalhador = new UsuarioBean();
                trabalhador.setId(rs.getLong("trabalhador_id"));
                c.setTrabalhador(trabalhador);
                
                candidaturas.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar candidaturas do trabalhador: " + e.getMessage(), e);
        }
        return candidaturas;
    }

    public int contarAprovados(Long trabalhoId) {
        String sql = "SELECT COUNT(*) FROM candidatura WHERE trabalho_id = ? AND status IN ('APROVADO', 'CONCLUIDO')";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao contar candidatos aprovados: " + e.getMessage(), e);
        }
    }

    public void aprovarCandidatura(Long candidaturaId, Long trabalhoId, int vagasTotal) {
        String sqlAprovar = "UPDATE candidatura SET status = 'APROVADO' WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            
            // Aprovar a escolhida
            PreparedStatement stmt1 = conn.prepareStatement(sqlAprovar);
            stmt1.setLong(1, candidaturaId);
            stmt1.executeUpdate();
            
            int aprovados = contarAprovados(trabalhoId);
            if (aprovados >= vagasTotal) {
                String sqlRejeitarPendentes = "UPDATE candidatura SET status = 'REJEITADO' WHERE trabalho_id = ? AND status = 'PENDENTE'";
                PreparedStatement stmt2 = conn.prepareStatement(sqlRejeitarPendentes);
                stmt2.setLong(1, trabalhoId);
                stmt2.executeUpdate();

                String sqlFecharTrabalho = "UPDATE trabalho SET status = 'EM_ANDAMENTO' WHERE id = ?";
                PreparedStatement stmt3 = conn.prepareStatement(sqlFecharTrabalho);
                stmt3.setLong(1, trabalhoId);
                stmt3.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao aprovar candidatura: " + e.getMessage(), e);
        }
    }

    public UsuarioBean buscarTrabalhadorAprovado(Long trabalhoId) {
        String sql = "SELECT trabalhador_id FROM candidatura WHERE trabalho_id = ? AND status IN ('APROVADO', 'CONCLUIDO') LIMIT 1";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                UsuarioBean trabalhador = new UsuarioBean();
                trabalhador.setId(rs.getLong("trabalhador_id"));
                return trabalhador;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar trabalhador aprovado: " + e.getMessage(), e);
        }
    }

    public void concluirCandidaturaAprovada(Long trabalhoId) {
        String sql = "UPDATE candidatura SET status = 'CONCLUIDO' WHERE trabalho_id = ? AND status = 'APROVADO'";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao concluir candidatura: " + e.getMessage(), e);
        }
    }
    public void deletar(Long id) {
        String sql = "DELETE FROM candidatura WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao deletar candidatura: " + e.getMessage(), e);
        }
    }

    public void reverterCandidaturaAprovada(Long trabalhoId) {
        String sql = "UPDATE candidatura SET status = 'PENDENTE' WHERE trabalho_id = ? AND status = 'APROVADO'";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao reverter candidatura: " + e.getMessage(), e);
        }
    }

    /**
     * Conta quantos trabalhos o freelancer já concluiu na plataforma.
     * Usado pelo MatchService para calcular o score de Histórico com dados reais.
     */
    public int contarProjetosConcluidos(Long trabalhadorId) {
        String sql = "SELECT COUNT(*) FROM candidatura WHERE trabalhador_id = ? AND status = 'CONCLUIDO'";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhadorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao contar projetos concluídos: " + e.getMessage(), e);
        }
    }

    public boolean existeCandidatura(Long trabalhoId, Long trabalhadorId) {
        String sql = "SELECT COUNT(*) FROM candidatura WHERE trabalho_id = ? AND trabalhador_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, trabalhoId);
            stmt.setLong(2, trabalhadorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao verificar se existe candidatura: " + e.getMessage(), e);
        }
    }
}
