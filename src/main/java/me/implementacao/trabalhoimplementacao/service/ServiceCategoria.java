package me.implementacao.trabalhoimplementacao.service;

import me.implementacao.trabalhoimplementacao.dao.CategoriaDAO;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.model.Usuario;

import java.util.List;


public class ServiceCategoria {
    private final CategoriaDAO categoriaDAO;
    private final ServiceUsuario serviceUsuario;

    public ServiceCategoria(CategoriaDAO categoriaDAO, ServiceUsuario serviceUsuario) {
        this.categoriaDAO = categoriaDAO;
        this.serviceUsuario = serviceUsuario;
    }

    // =====================================================
    // CONSULTA (qualquer usuário: alimenta o filtro do feed e o cadastro de notícias)
    // =====================================================

    public List<Categoria> listar() {
        return categoriaDAO.listar();
    }

    public Categoria buscarPorId(int id) throws ValidacaoException {
        Categoria categoria = categoriaDAO.buscarPorId(id);

        if (categoria == null) {
            throw new ValidacaoException("Categoria não encontrada");
        }
        return categoria;
    }

    // =====================================================
    // GESTÃO (somente ADMINISTRADOR)
    // =====================================================

    public void cadastrar(Usuario executor, Categoria categoria) throws ValidacaoException {
        serviceUsuario.exigirAdministrador(executor);

        if (categoria == null) {
            throw new ValidacaoException("Dados da categoria não encontrados");
        }

        String nome = validarNome(categoria.getNome());

        if (!categoriaDAO.buscarPorNome(nome).isEmpty()) {
            throw new ValidacaoException("Já existe uma categoria com esse nome");
        }

        categoria.setNome(nome);

        if (!categoriaDAO.inserir(categoria)) {
            throw new ValidacaoException("Não foi possível cadastrar a categoria");
        }
    }

    public void atualizar(Usuario executor, Categoria categoria) throws ValidacaoException {
        serviceUsuario.exigirAdministrador(executor);

        if (categoria == null) {
            throw new ValidacaoException("Dados da categoria não encontrados");
        }

        if (categoriaDAO.buscarPorId(categoria.getId()) == null) {
            throw new ValidacaoException("Categoria não encontrada");
        }

        String nome = validarNome(categoria.getNome());

        // o nome pode repetir apenas na própria categoria (ex.: salvar sem mudar nada)
        for (Categoria existente : categoriaDAO.buscarPorNome(nome)) {
            if (existente.getId() != categoria.getId()) {
                throw new ValidacaoException("Já existe uma categoria com esse nome");
            }
        }

        categoria.setNome(nome);

        if (!categoriaDAO.atualizar(categoria)) {
            throw new ValidacaoException("Não foi possível atualizar a categoria");
        }
    }

    public void excluir(Usuario executor, int id) throws ValidacaoException {
        serviceUsuario.exigirAdministrador(executor);

        if (categoriaDAO.buscarPorId(id) == null) {
            throw new ValidacaoException("Categoria não encontrada");
        }

        // o banco usa ON DELETE RESTRICT: falha se ainda houver notícias nessa categoria
        if (!categoriaDAO.excluir(id)) {
            throw new ValidacaoException("Não foi possível excluir a categoria. Verifique se existem notícias vinculadas a ela");
        }
    }

    // =====================================================
    // APOIO
    // =====================================================

    private String validarNome(String nome) throws ValidacaoException {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome da categoria não informado");
        }

        String nomeFormatado = nome.trim();

        if (nomeFormatado.length() > 60) {
            throw new ValidacaoException("Nome da categoria muito longo, mantenha abaixo de 60 caracteres");
        }
        return nomeFormatado;
    }
}
