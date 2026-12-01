package me.implementacao.trabalhoimplementacao.service;

import me.implementacao.trabalhoimplementacao.dao.CategoriaDAO;
import me.implementacao.trabalhoimplementacao.dao.NoticiaDAO;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.model.Noticia;
import me.implementacao.trabalhoimplementacao.model.Usuario;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;


public class ServiceNoticia {
    private static final String RASCUNHO = "RASCUNHO";
    private static final String PUBLICADA = "PUBLICADA";
    private static final String ARQUIVADA = "ARQUIVADA";

    // Limite da coluna TEXT do MySQL (em bytes)
    private static final int TEXTO_MAX_BYTES = 65535;

    private final NoticiaDAO noticiaDAO;
    private final CategoriaDAO categoriaDAO;
    private final ServiceUsuario serviceUsuario;

    public ServiceNoticia(NoticiaDAO noticiaDAO, CategoriaDAO categoriaDAO, ServiceUsuario serviceUsuario) {
        this.noticiaDAO = noticiaDAO;
        this.categoriaDAO = categoriaDAO;
        this.serviceUsuario = serviceUsuario;
    }

    // =====================================================
    // FEED (somente notícias PUBLICADAS)
    // =====================================================

    /** Destaques no topo, depois da mais recente para a mais antiga. */
    public List<Noticia> listarFeed() {
        return noticiaDAO.buscarPublicadas();
    }

    public List<Noticia> filtrarPorCategoria(int categoriaId) {
        return noticiaDAO.buscarPorCategoria(categoriaId);
    }

    /** Busca no título, resumo e texto. Termo vazio devolve o feed completo. */
    public List<Noticia> buscarPorPalavraChave(String termo) throws ValidacaoException {
        if (termo == null || termo.isBlank()) {
            return listarFeed();
        }

        String termoFormatado = termo.trim();

        if (termoFormatado.length() > 100) {
            throw new ValidacaoException("Termo de busca muito longo, mantenha abaixo de 100 caracteres");
        }

        List<Noticia> resultado = noticiaDAO.buscaPorPalavraChave(termoFormatado);

        // o DAO ordena só por data; a ordenação é estável, então a data é mantida dentro de cada grupo
        resultado.sort(Comparator.comparing(Noticia::isDestaque).reversed());
        return resultado;
    }

    /**
     * Visualização completa. Notícia publicada é visível para qualquer um;
     * rascunho e arquivada só para a equipe (EDITOR ou ADMINISTRADOR).
     */
    public Noticia visualizar(int id, Usuario logado) throws ValidacaoException {
        Noticia noticia = carregar(id);

        if (!PUBLICADA.equals(noticia.getStatus())) {
            try {
                serviceUsuario.exigirEditorOuAdministrador(logado);
            } catch (ValidacaoException e) {
                throw new ValidacaoException("Notícia não disponível");
            }
        }
        return noticia;
    }

    // =====================================================
    // GESTÃO (EDITOR ou ADMINISTRADOR)
    // =====================================================

    /** Todas as notícias, de qualquer situação, para a tela de gerenciamento. */
    public List<Noticia> listarTodas(Usuario executor) throws ValidacaoException {
        serviceUsuario.exigirEditorOuAdministrador(executor);
        return noticiaDAO.listar();
    }

    /** Toda notícia nova nasce como RASCUNHO; use publicar() depois. */
    public void cadastrar(Usuario executor, Noticia noticia) throws ValidacaoException {
        Usuario autor = serviceUsuario.exigirEditorOuAdministrador(executor);

        if (noticia == null) {
            throw new ValidacaoException("Dados da notícia não encontrados");
        }

        validarCampos(noticia);
        noticia.setAutor(autor);

        if (!noticiaDAO.inserir(noticia)) {
            throw new ValidacaoException("Não foi possível cadastrar a notícia");
        }
    }

    /** Edita título, resumo, texto, imagem e categoria. Situação, destaque e autor não mudam por aqui. */
    public void atualizar(Usuario executor, Noticia noticia) throws ValidacaoException {
        serviceUsuario.exigirEditorOuAdministrador(executor);

        if (noticia == null) {
            throw new ValidacaoException("Dados da notícia não encontrados");
        }

        carregar(noticia.getId());
        validarCampos(noticia);

        if (!noticiaDAO.atualizar(noticia)) {
            throw new ValidacaoException("Não foi possível atualizar a notícia");
        }
    }

    public void publicar(Usuario executor, int id) throws ValidacaoException {
        alterarStatus(executor, id, PUBLICADA);
    }

    public void arquivar(Usuario executor, int id) throws ValidacaoException {
        alterarStatus(executor, id, ARQUIVADA);
    }

    public void voltarParaRascunho(Usuario executor, int id) throws ValidacaoException {
        alterarStatus(executor, id, RASCUNHO);
    }

    public void alterarDestaque(Usuario executor, int id, boolean destaque) throws ValidacaoException {
        serviceUsuario.exigirEditorOuAdministrador(executor);

        Noticia noticia = carregar(id);

        if (destaque && !PUBLICADA.equals(noticia.getStatus())) {
            throw new ValidacaoException("Apenas notícias publicadas podem ficar em destaque");
        }

        if (destaque == noticia.isDestaque()) {
            return;
        }

        noticia.setDestaque(destaque);

        if (!noticiaDAO.alterarDestaque(noticia)) {
            throw new ValidacaoException("Não foi possível alterar o destaque da notícia");
        }
    }

    // =====================================================
    // APOIO
    // =====================================================

    private void alterarStatus(Usuario executor, int id, String novoStatus) throws ValidacaoException {
        serviceUsuario.exigirEditorOuAdministrador(executor);

        Noticia noticia = carregar(id);

        // o DAO regrava publicada_em ao publicar: repetir a ação mudaria a data de publicação
        if (novoStatus.equals(noticia.getStatus())) {
            throw new ValidacaoException("A notícia já está com a situação " + novoStatus);
        }

        noticia.setStatus(novoStatus);

        if (!noticiaDAO.atualizarStatus(noticia)) {
            throw new ValidacaoException("Não foi possível alterar a situação da notícia");
        }

        // destaque só faz sentido em notícia publicada
        if (!PUBLICADA.equals(novoStatus) && noticia.isDestaque()) {
            noticia.setDestaque(false);
            noticiaDAO.alterarDestaque(noticia);
        }
    }

    private Noticia carregar(int id) throws ValidacaoException {
        Noticia noticia = noticiaDAO.buscaPorId(id);

        if (noticia == null) {
            throw new ValidacaoException("Notícia não encontrada");
        }
        return noticia;
    }

    /** Valida e normaliza os campos editáveis; troca a categoria do objeto pela que está no banco. */
    private void validarCampos(Noticia noticia) throws ValidacaoException {
        noticia.setTitulo(validarTexto(noticia.getTitulo(), "Título", 200));
        noticia.setResumo(validarTexto(noticia.getResumo(), "Resumo", 500));

        String texto = noticia.getTexto();

        if (texto == null || texto.isBlank()) {
            throw new ValidacaoException("Texto não informado");
        }

        texto = texto.trim();

        if (texto.getBytes(StandardCharsets.UTF_8).length > TEXTO_MAX_BYTES) {
            throw new ValidacaoException("Texto muito longo, reduza o tamanho da notícia");
        }
        noticia.setTexto(texto);

        // imagem de capa é opcional
        String imagem = noticia.getImagem_capa();

        if (imagem == null || imagem.isBlank()) {
            noticia.setImagem_capa(null);
        } else {
            imagem = imagem.trim();

            if (imagem.length() > 500) {
                throw new ValidacaoException("Caminho da imagem muito longo, mantenha abaixo de 500 caracteres");
            }
            noticia.setImagem_capa(imagem);
        }

        if (noticia.getCategoria() == null) {
            throw new ValidacaoException("Categoria não informada");
        }

        Categoria categoria = categoriaDAO.buscarPorId(noticia.getCategoria().getId());

        if (categoria == null) {
            throw new ValidacaoException("Categoria não encontrada");
        }
        noticia.setCategoria(categoria);
    }

    private String validarTexto(String valor, String campo, int maximo) throws ValidacaoException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException(campo + " não informado");
        }

        String formatado = valor.trim();

        if (formatado.length() > maximo) {
            throw new ValidacaoException(campo + " muito longo, mantenha abaixo de " + maximo + " caracteres");
        }
        return formatado;
    }
}
