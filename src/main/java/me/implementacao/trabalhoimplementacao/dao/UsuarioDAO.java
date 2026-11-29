package me.implementacao.trabalhoimplementacao.dao;

import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private final Conexao conn;

    public UsuarioDAO(Conexao conexao){
        this.conn = conexao;
    }

    public boolean inserir(Usuario usuario){

        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){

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

    //Metodo não atualiza senha
    public boolean atualizar(Usuario usuario){

        String sql = "UPDATE usuario SET nome = ?, email = ?, perfil = ? WHERE id = ?";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getPerfil());
            stmt.setInt(4, usuario.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizarSenha(int id, String senhaHash){
        String sql = "UPDATE usuario SET senha_hash = ? WHERE id = ?";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, senhaHash);
            stmt.setInt(2, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(int id){
        String sql = "UPDATE usuario SET ativo = ? WHERE id = ?";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setBoolean(1, false);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Usuario> buscarPorNome(String nome){
        String sql = "SELECT * FROM usuario WHERE nome LIKE ? ORDER BY nome";

        List<Usuario> lista = new ArrayList<>();

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, "%"+nome+"%");

            try (ResultSet rs = stmt.executeQuery()){
                while (rs.next()){
                    lista.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Usuario buscarPorId(int id){
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, id);

            try(ResultSet rs = stmt.executeQuery()){
                if (rs.next()){
                    return  montar(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Usuario> listar(){
        String sql = "SELECT * FROM usuario";
        List<Usuario> lista = new ArrayList<>();
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql); ResultSet rs = stmt.executeQuery()){

            while (rs.next()){
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean ativar(int id){
        String sql = "UPDATE usuario SET ativo = ? WHERE id = ?";
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setBoolean(1, true);
            stmt.setInt(2, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Usuario buscarPorEmail(String email){
        String sql = "SELECT * FROM usuario WHERE email = ?";
        List<Usuario> lista = new ArrayList<>();
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    return montar(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    //monta o usuario
    private Usuario montar(ResultSet rs) throws SQLException{
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha_hash(rs.getString("senha_hash"));
        usuario.setPerfil(rs.getString("perfil"));
        usuario.setAtivo(rs.getBoolean("ativo"));
        usuario.setData_cadastro(rs.getTimestamp("criado_em").toLocalDateTime());
        return usuario;
    }

}
