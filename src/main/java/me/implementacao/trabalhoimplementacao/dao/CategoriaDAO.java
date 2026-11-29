package me.implementacao.trabalhoimplementacao.dao;

import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    private final Conexao conn;

    public CategoriaDAO(Conexao conexao) {
        this.conn = conexao;
    }

    public boolean inserir(Categoria categoria){
        String sql = "INSERT INTO categoria (nome) VALUES (?)";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, categoria.getNome());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(int id){
        String sql = "DELETE FROM categoria WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizar(Categoria categoria){
        String sql = "UPDATE categoria SET nome = ? WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, categoria.getNome());
            stmt.setInt(2, categoria.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Categoria> listar(){
        String sql = "SELECT * FROM categoria";
        List<Categoria> lista = new ArrayList<>();

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql); ResultSet rs = stmt.executeQuery()){
            while(rs.next()){
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Categoria buscarPorId(int id){
        String sql = "SELECT * FROM categoria WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    return montar(rs);
                }
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public List<Categoria> buscarPorNome(String nome){
        String sql = "SELECT * FROM categoria WHERE nome = ?";
        List<Categoria> lista = new ArrayList<>();
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, nome);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Categoria montar(ResultSet rs) throws SQLException{
        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("id"));
        categoria.setNome(rs.getString("nome"));
        return categoria;
    }
}
