package me.implementacao.trabalhoimplementacao.dao;

import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.model.Usuario;

import java.sql.*;

public class UsuarioDAO {
    private final Conexao conn;

    public UsuarioDAO(Conexao conexao){
        this.conn = new Conexao();
    }

    public boolean inserir(Usuario usuario){
        if(conn.getConexao() == null) return false;

        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try(PreparedStatement stmt = conn.getConexao().prepareStatement(sql)){

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha_hash());
            stmt.setString(4, usuario.getPerfil());
            stmt.setBoolean(5, usuario.isAtivo());

            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizar(Usuario usuario){
        if(conn.getConexao() == null) return false;

        String sql = "UPDATE usuario SET nome = ?, email = ?, senha_hash = ?, perfil = ? WHERE id = ?";
        try(PreparedStatement stmt = conn.getConexao().prepareStatement(sql)){

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha_hash());
            stmt.setString(4, usuario.getPerfil());
            stmt.setInt(5, usuario.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
