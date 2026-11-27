package me.implementacao.trabalhoimplementacao.model;

import java.time.LocalDateTime;

public class Noticia {
    private int id;
    private String titulo;
    private String resumo;
    private String texto;
    private Categoria categoria;
    private Usuario autor;
    private String status;
    private String imagem_capa;
    private LocalDateTime data_criacao;
    private LocalDateTime data_atualizada;
    private LocalDateTime data_publicacao;
    private boolean destaque;

    public Noticia() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImagem_capa() {
        return imagem_capa;
    }

    public void setImagem_capa(String imagem_capa) {
        this.imagem_capa = imagem_capa;
    }

    public LocalDateTime getData_criacao() {
        return data_criacao;
    }

    public void setData_criacao(LocalDateTime data_criacao) {
        this.data_criacao = data_criacao;
    }

    public LocalDateTime getData_atualizada() {
        return data_atualizada;
    }

    public void setData_atualizada(LocalDateTime data_atualizada) {
        this.data_atualizada = data_atualizada;
    }

    public LocalDateTime getData_publicacao() {
        return data_publicacao;
    }

    public void setData_publicacao(LocalDateTime data_publicacao) {
        this.data_publicacao = data_publicacao;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }
}
