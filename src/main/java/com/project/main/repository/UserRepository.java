/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project.main.repository;

import com.project.main.model.UsuarioBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.stereotype.Repository;

/**
 *
 * @author pedro
 */
@Repository
public class UserRepository {
    
     public void register(UsuarioBean user) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "insert into usuario (nome, email, senha, cidade, estado, habilidades, pretensao_valor_hora) values (?,?,?,?,?,?,?)");
            stmt.setString(1, user.getNome());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getSenha());
            stmt.setString(4, user.getCidade());
            stmt.setString(5, user.getEstado());
            stmt.setString(6, user.getHabilidades());
            stmt.setBigDecimal(7, user.getPretensaoValorHora());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new SQLException("Nenhuma linha afetada");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao cadastrar: " + e.getMessage(), e);
        }
    }

    public UsuarioBean login(String email, String senha) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "select * from usuario where email = ? and senha = ?");
            stmt.setString(1, email);
            stmt.setString(2, senha);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                UsuarioBean user = new UsuarioBean();
                user.setId(rs.getLong("id"));
                user.setNome(rs.getString("nome"));
                user.setEmail(rs.getString("email"));
                user.setSenha(rs.getString("senha"));
                user.setHabilidades(rs.getString("habilidades"));
                user.setPretensaoValorHora(rs.getBigDecimal("pretensao_valor_hora"));
                
                return user;
            }
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar usuário: " + e.getMessage(), e);
        }
    }

    public boolean emailJaExiste(String email) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "select id from usuario where email = ?"
            );
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao verificar email: " + e.getMessage(), e);
        }
    }

    public UsuarioBean buscarPorId(Long id) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "select * from usuario where id = ?"
            );
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                UsuarioBean user = new UsuarioBean();
                user.setId(rs.getLong("id"));
                user.setNome(rs.getString("nome"));
                user.setEmail(rs.getString("email"));
                user.setCidade(rs.getString("cidade"));
                user.setEstado(rs.getString("estado"));
                user.setNotaMedia(rs.getDouble("nota_media"));
                user.setHabilidades(rs.getString("habilidades"));
                user.setPretensaoValorHora(rs.getBigDecimal("pretensao_valor_hora"));
                return user;
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar usuário: " + e.getMessage(), e);
        }
    }

    public void atualizarPerfil(UsuarioBean user) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "update usuario set cidade = ?, estado = ?, habilidades = ?, pretensao_valor_hora = ? where id = ?"
            );
            stmt.setString(1, user.getCidade());
            stmt.setString(2, user.getEstado());
            stmt.setString(3, user.getHabilidades());
            stmt.setBigDecimal(4, user.getPretensaoValorHora());
            stmt.setLong(5, user.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao atualizar perfil: " + e.getMessage(), e);
        }
    }

    public void atualizarNotaMedia(Long usuarioId) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE usuario SET nota_media = (SELECT AVG(nota) FROM avaliacao WHERE avaliado_id = ?) WHERE id = ?"
            );
            stmt.setLong(1, usuarioId);
            stmt.setLong(2, usuarioId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao atualizar nota média do usuário: " + e.getMessage(), e);
        }
    }
}
