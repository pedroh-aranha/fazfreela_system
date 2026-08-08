package com.project.main.repository;

import com.project.main.model.TrabalhoBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class TrabalhoRepository {

    public TrabalhoRepository() {
        inicializarColunas();
    }

    private void inicializarColunas() {
        try {
            Connection conn = Conexao.conectar();
            try (PreparedStatement stmt = conn.prepareStatement("ALTER TABLE trabalho ADD COLUMN vagas INT NOT NULL DEFAULT 1")) {
                stmt.executeUpdate();
            } catch (SQLException ignored) {}
            try (PreparedStatement stmt = conn.prepareStatement("ALTER TABLE trabalho ADD COLUMN prazo_dias INT NOT NULL DEFAULT 2")) {
                stmt.executeUpdate();
            } catch (SQLException ignored) {}
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void criar(TrabalhoBean trabalho) {
        String sql = "INSERT INTO trabalho (titulo, descricao, cidade, estado, data_servico, valor, horas_jornada, habilidades_exigidas, status, contratante_id, endereco, vagas, prazo_dias) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sql = "INSERT INTO trabalho (titulo, descricao, cidade, estado, data_servico, valor, horas_jornada, habilidades_exigidas, status, contratante_id, endereco, modalidade) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, trabalho.getTitulo());
            stmt.setString(2, trabalho.getDescricao());
            stmt.setString(3, trabalho.getCidade());
            stmt.setString(4, trabalho.getEstado());
            if (trabalho.getDataServico() != null) {
                stmt.setTimestamp(5, Timestamp.valueOf(trabalho.getDataServico()));
            } else {
                stmt.setNull(5, java.sql.Types.TIMESTAMP);
            }
            stmt.setBigDecimal(6, trabalho.getValor());
            if (trabalho.getHorasJornada() != null) {
                stmt.setInt(7, trabalho.getHorasJornada());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }
            stmt.setString(8, trabalho.getHabilidadesExigidas());
            stmt.setString(9, trabalho.getStatus());
            stmt.setLong(10, trabalho.getContratante().getId());
            stmt.setString(11, trabalho.getEndereco());
            stmt.setInt(12, trabalho.getVagas() != null ? trabalho.getVagas() : 1);
            stmt.setInt(13, trabalho.getPrazoDias() != null ? trabalho.getPrazoDias() : 2);
            stmt.setString(12, trabalho.getModalidade());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao criar trabalho: " + e.getMessage(), e);
        }
    }

    private void preencherBean(ResultSet rs, TrabalhoBean t) throws SQLException {
        t.setId(rs.getLong("id"));
        t.setTitulo(rs.getString("titulo"));
        t.setDescricao(rs.getString("descricao"));
        t.setEndereco(rs.getString("endereco"));
        t.setCidade(rs.getString("cidade"));
        t.setEstado(rs.getString("estado"));
        if (rs.getTimestamp("data_servico") != null) {
            t.setDataServico(rs.getTimestamp("data_servico").toLocalDateTime());
        }
        t.setValor(rs.getBigDecimal("valor"));
        t.setStatus(rs.getString("status"));
        int horas = rs.getInt("horas_jornada");
        if (!rs.wasNull()) t.setHorasJornada(horas);
        t.setHabilidadesExigidas(rs.getString("habilidades_exigidas"));

        int vagas = rs.getInt("vagas");
        t.setVagas(rs.wasNull() ? 1 : vagas);

        int prazoDias = rs.getInt("prazo_dias");
        t.setPrazoDias(rs.wasNull() ? 2 : prazoDias);

        com.project.main.model.UsuarioBean contratante = new com.project.main.model.UsuarioBean();
        contratante.setId(rs.getLong("contratante_id"));
        t.setContratante(contratante);
    }

    public List<TrabalhoBean> listar() {
        List<TrabalhoBean> trabalhos = new ArrayList<>();
        String sql = "SELECT * FROM trabalho WHERE status = 'ABERTO'";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                TrabalhoBean t = new TrabalhoBean();
                preencherBean(rs, t);
                t.setId(rs.getLong("id"));
                t.setTitulo(rs.getString("titulo"));
                t.setDescricao(rs.getString("descricao"));
                t.setEndereco(rs.getString("endereco"));
                t.setCidade(rs.getString("cidade"));
                t.setEstado(rs.getString("estado"));
                if (rs.getTimestamp("data_servico") != null) {
                    t.setDataServico(rs.getTimestamp("data_servico").toLocalDateTime());
                }
                t.setValor(rs.getBigDecimal("valor"));
                t.setStatus(rs.getString("status"));
                int horas = rs.getInt("horas_jornada");
                if (!rs.wasNull()) t.setHorasJornada(horas);
                t.setHabilidadesExigidas(rs.getString("habilidades_exigidas"));
                t.setModalidade(rs.getString("modalidade"));
                
                com.project.main.model.UsuarioBean contratante = new com.project.main.model.UsuarioBean();
                contratante.setId(rs.getLong("contratante_id"));
                t.setContratante(contratante);
                
                trabalhos.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar trabalhos: " + e.getMessage(), e);
        }
        return trabalhos;
    }

    public void editar(TrabalhoBean trabalho) {
        String sql = "UPDATE trabalho SET titulo = ?, descricao = ?, cidade = ?, estado = ?, data_servico = ?, valor = ?, horas_jornada = ?, habilidades_exigidas = ?, status = ?, contratante_id = ?, endereco = ?, vagas = ?, prazo_dias = ? WHERE id = ?";
        String sql = "UPDATE trabalho SET titulo = ?, descricao = ?, cidade = ?, estado = ?, data_servico = ?, valor = ?, horas_jornada = ?, habilidades_exigidas = ?, status = ?, contratante_id = ?, endereco = ?, modalidade = ? WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, trabalho.getTitulo());
            stmt.setString(2, trabalho.getDescricao());
            stmt.setString(3, trabalho.getCidade());
            stmt.setString(4, trabalho.getEstado());
            if (trabalho.getDataServico() != null) {
                stmt.setTimestamp(5, Timestamp.valueOf(trabalho.getDataServico()));
            } else {
                stmt.setNull(5, java.sql.Types.TIMESTAMP);
            }
            stmt.setBigDecimal(6, trabalho.getValor());
            if (trabalho.getHorasJornada() != null) {
                stmt.setInt(7, trabalho.getHorasJornada());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }
            stmt.setString(8, trabalho.getHabilidadesExigidas());
            stmt.setString(9, trabalho.getStatus());
            stmt.setLong(10, trabalho.getContratante().getId());
            stmt.setString(11, trabalho.getEndereco());
            stmt.setInt(12, trabalho.getVagas() != null ? trabalho.getVagas() : 1);
            stmt.setInt(13, trabalho.getPrazoDias() != null ? trabalho.getPrazoDias() : 2);
            stmt.setLong(14, trabalho.getId());
            stmt.setString(12, trabalho.getModalidade());
            stmt.setLong(13, trabalho.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao editar trabalho: " + e.getMessage(), e);
        }
    }

    public TrabalhoBean buscarPorId(Long id) {
        String sql = "SELECT * FROM trabalho WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                TrabalhoBean t = new TrabalhoBean();
                preencherBean(rs, t);
                t.setId(rs.getLong("id"));
                t.setTitulo(rs.getString("titulo"));
                t.setDescricao(rs.getString("descricao"));
                t.setEndereco(rs.getString("endereco"));
                t.setCidade(rs.getString("cidade"));
                t.setEstado(rs.getString("estado"));
                if (rs.getTimestamp("data_servico") != null) {
                    t.setDataServico(rs.getTimestamp("data_servico").toLocalDateTime());
                }
                t.setValor(rs.getBigDecimal("valor"));
                t.setStatus(rs.getString("status"));
                int horas = rs.getInt("horas_jornada");
                if (!rs.wasNull()) t.setHorasJornada(horas);
                t.setHabilidadesExigidas(rs.getString("habilidades_exigidas"));
                t.setModalidade(rs.getString("modalidade"));
                
                com.project.main.model.UsuarioBean contratante = new com.project.main.model.UsuarioBean();
                contratante.setId(rs.getLong("contratante_id"));
                t.setContratante(contratante);
                
                return t;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar trabalho: " + e.getMessage(), e);
        }
        return null;
    }

    public void deletar(Long id) {
        String sql = "DELETE FROM trabalho WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao deletar trabalho: " + e.getMessage(), e);
        }
    }

    public List<TrabalhoBean> listarPorContratante(Long idContratante) {
        List<TrabalhoBean> trabalhos = new ArrayList<>();
        String sql = "SELECT * FROM trabalho WHERE contratante_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, idContratante);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                TrabalhoBean t = new TrabalhoBean();
                preencherBean(rs, t);
                t.setId(rs.getLong("id"));
                t.setTitulo(rs.getString("titulo"));
                t.setDescricao(rs.getString("descricao"));
                t.setEndereco(rs.getString("endereco"));
                t.setCidade(rs.getString("cidade"));
                t.setEstado(rs.getString("estado"));
                if (rs.getTimestamp("data_servico") != null) {
                    t.setDataServico(rs.getTimestamp("data_servico").toLocalDateTime());
                }
                t.setValor(rs.getBigDecimal("valor"));
                t.setStatus(rs.getString("status"));
                int horas = rs.getInt("horas_jornada");
                if (!rs.wasNull()) t.setHorasJornada(horas);
                t.setHabilidadesExigidas(rs.getString("habilidades_exigidas"));
                t.setModalidade(rs.getString("modalidade"));
                
                com.project.main.model.UsuarioBean contratante = new com.project.main.model.UsuarioBean();
                contratante.setId(rs.getLong("contratante_id"));
                t.setContratante(contratante);
                
                trabalhos.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar trabalhos do contratante: " + e.getMessage(), e);
        }
        return trabalhos;
    }

    public void atualizarStatus(Long trabalhoId, String status) {
        String sql = "UPDATE trabalho SET status = ? WHERE id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setLong(2, trabalhoId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao atualizar status do trabalho: " + e.getMessage(), e);
        }
    }
}
