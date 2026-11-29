package me.implementacao.trabalhoimplementacao.dao;

import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.model.Noticia;
import me.implementacao.trabalhoimplementacao.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {
    private final Conexao conn;

    public NoticiaDAO(Conexao conn) {
        this.conn = conn;
    }

    public boolean inserir(Noticia noticia) {
        String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, usuario_id) VALUES (?, ?, ?, ?, ?, ?)";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagem_capa());
            stmt.setInt(5, noticia.getCategoria().getId());
            stmt.setInt(6, noticia.getAutor().getId());

            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean atualizar(Noticia noticia) {
        String sql = "UPDATE noticia SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, categoria_id = ? WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setString(4, noticia.getImagem_capa());
            stmt.setInt(5, noticia.getCategoria().getId());
            stmt.setInt(6, noticia.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Arquivado = excluir, rasconho e publicado
    public boolean atualizarStatus(Noticia noticia) {
        String sql = "UPDATE noticia SET status = ?, " +
                "publicada_em = CASE " +
                "WHEN ? = 'PUBLICADA' THEN CURRENT_TIMESTAMP " +
                "WHEN ? = 'RASCUNHO' THEN NULL " +
                "ELSE publicada_em END WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, noticia.getStatus());
            stmt.setString(2, noticia.getStatus());
            stmt.setString(3, noticia.getStatus());
            stmt.setInt(4, noticia.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean alterarDestaque(Noticia noticia) {
        String sql = "UPDATE noticia SET destaque = ? WHERE id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setBoolean(1, noticia.isDestaque());
            stmt.setInt(2, noticia.getId());;
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Noticia buscaPorId(int id) {
        String sql = "SELECT n.*, c.nome AS categoria_nome, u.nome AS autor_nome " +
                "FROM noticia n " +
                "INNER JOIN categoria c ON n.categoria_id = c.id " +
                "INNER JOIN usuario u ON n.usuario_id = u.id " +
                "WHERE n.id = ?";

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){

            stmt.setInt(1, id);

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

    public List<Noticia> buscaPorPalavraChave(String palavraChave) {
        String sql = "SELECT n.*, c.nome AS categoria_nome, u.nome AS autor_nome " +
                "FROM noticia n " +
                "INNER JOIN categoria c ON n.categoria_id = c.id " +
                "INNER JOIN usuario u ON n.usuario_id = u.id " +
                "WHERE n.status = 'PUBLICADA' AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?)" +
                "ORDER BY n.publicada_em DESC";

        List<Noticia> lista = new ArrayList<>();

        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)){
            stmt.setString(1, "%" + palavraChave + "%");
            stmt.setString(2, "%" + palavraChave + "%");
            stmt.setString(3, "%" + palavraChave + "%");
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

    public List<Noticia> listar() {
        String sql = "SELECT n.*, c.nome AS categoria_nome, u.nome AS autor_nome " +
                "FROM noticia n " +
                "INNER JOIN categoria c ON n.categoria_id = c.id " +
                "INNER JOIN usuario u ON n.usuario_id = u.id " +
                "ORDER BY n.criada_em DESC";
        List<Noticia> lista = new ArrayList<>();
        try(Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql); ResultSet rs = stmt.executeQuery()){

            while (rs.next()){
                lista.add(montar(rs));
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return lista;
    }

    public List<Noticia> buscarPorCategoria(int id) {

        String sql = "SELECT n.*, c.nome AS categoria_nome, " +
                "u.nome AS autor_nome " +
                "FROM noticia n " +
                "INNER JOIN categoria c ON n.categoria_id = c.id " +
                "INNER JOIN usuario u ON n.usuario_id = u.id " +
                "WHERE n.categoria_id = ? " +
                "AND n.status = 'PUBLICADA' " +
                "ORDER BY n.destaque DESC, n.publicada_em DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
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

    public List<Noticia> buscarPublicadas() {

        String sql = "SELECT n.*, c.nome AS categoria_nome, " +
                "u.nome AS autor_nome " +
                "FROM noticia n " +
                "INNER JOIN categoria c ON n.categoria_id = c.id " +
                "INNER JOIN usuario u ON n.usuario_id = u.id " +
                "WHERE n.status = 'PUBLICADA' "+
                "ORDER BY n.destaque DESC, n.publicada_em DESC, n.id DESC";

        List<Noticia> lista = new ArrayList<>();

        try (Connection con = conn.getConexao(); PreparedStatement stmt = con.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    private Noticia montar(ResultSet rs) throws SQLException {
        Noticia noticia = new Noticia();
        noticia.setId(rs.getInt("id"));
        noticia.setTitulo(rs.getString("titulo"));
        noticia.setResumo(rs.getString("resumo"));
        noticia.setTexto(rs.getString("texto"));
        noticia.setImagem_capa(rs.getString("imagem_capa"));
        noticia.setStatus(rs.getString("status"));
        noticia.setDestaque(rs.getBoolean("destaque"));


        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("categoria_id"));
        categoria.setNome(rs.getString("categoria_nome"));
        noticia.setCategoria(categoria);

        Usuario autor = new Usuario();
        autor.setId(rs.getInt("usuario_id"));
        autor.setNome(rs.getString("autor_nome"));
        noticia.setAutor(autor);

        noticia.setData_criacao(
                rs.getTimestamp("criada_em").toLocalDateTime()
        );

        noticia.setData_atualizada(
                rs.getTimestamp("atualizada_em").toLocalDateTime()
        );

        Timestamp publicacao = rs.getTimestamp("publicada_em");

        if (publicacao != null) {
            noticia.setData_publicacao(publicacao.toLocalDateTime());
        }

        return noticia;
    }

}
