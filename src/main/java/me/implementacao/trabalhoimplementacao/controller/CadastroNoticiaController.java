package me.implementacao.trabalhoimplementacao.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.dao.CategoriaDAO;
import me.implementacao.trabalhoimplementacao.dao.NoticiaDAO;
import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.model.Noticia;
import me.implementacao.trabalhoimplementacao.model.Usuario;
import me.implementacao.trabalhoimplementacao.service.ServiceCategoria;
import me.implementacao.trabalhoimplementacao.service.ServiceNoticia;
import me.implementacao.trabalhoimplementacao.service.ServiceUsuario;
import me.implementacao.trabalhoimplementacao.service.ValidacaoException;
import me.implementacao.trabalhoimplementacao.util.Sessao;

import java.io.File;
import java.time.format.DateTimeFormatter;

public class CadastroNoticiaController {
    // Formulário
    @FXML private Label lblTituloForm, lblMensagem;
    @FXML private TextField txtTitulo, txtImagemCapa;
    @FXML private TextArea taResumo, taTexto;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private ComboBox<String> cbStatus;
    @FXML private CheckBox chkDestaque;
    @FXML private Button btnEscolherImagem, btnSalvar, btnLimpar;

    // Lista
    @FXML private TextField txtFiltro;
    @FXML private ComboBox<String> cbFiltroStatus;
    @FXML private Button btnFiltrar, btnPublicar, btnVoltarRascunho,
            btnAlternarDestaque, btnArquivar;
    @FXML private TableView<Noticia> tabelaNoticias;
    @FXML private TableColumn<Noticia, String> colTitulo, colCategoria, colStatus,
            colDestaque, colData;

    private static final String RASCUNHO = "RASCUNHO";
    private static final String PUBLICADA = "PUBLICADA";
    private static final String ARQUIVADA = "ARQUIVADA";
    private static final String TODAS = "TODAS";   // só no filtro da lista

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Conexao conexao = new Conexao();
    private final ServiceUsuario serviceUsuario = new ServiceUsuario(new UsuarioDAO(conexao));
    private final ServiceCategoria serviceCategoria = new ServiceCategoria(new CategoriaDAO(conexao), serviceUsuario);
    private final ServiceNoticia serviceNoticia =
            new ServiceNoticia(new NoticiaDAO(conexao), new CategoriaDAO(conexao), serviceUsuario);

    private final ObservableList<Noticia> noticias = FXCollections.observableArrayList();
    private FilteredList<Noticia> filtradas;
    private Noticia noticiaEmEdicao;

    // Ação do service que age sobre uma notícia já existente (publicar, arquivar...).
    @FunctionalInterface
    private interface AcaoNoticia {
        void executar(Usuario executor, int id) throws ValidacaoException;
    }

    @FXML
    private void initialize() {
        configurarCombos();
        configurarTabela();
        limparFormulario();
        esconderMensagem();

        carregarCategorias();
        carregarNoticias();
    }

    @FXML
    private void aoClicarEscolherImagem() {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher imagem de capa");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));

        File arquivo = seletor.showOpenDialog(btnEscolherImagem.getScene().getWindow());
        if (arquivo != null) {
            txtImagemCapa.setText(arquivo.getAbsolutePath());
        }
    }

    @FXML
    private void aoClicarSalvar() {
        esconderMensagem();

        Noticia noticia = new Noticia();
        noticia.setTitulo(txtTitulo.getText());
        noticia.setResumo(taResumo.getText());
        noticia.setTexto(taTexto.getText());
        noticia.setImagem_capa(txtImagemCapa.getText());
        noticia.setCategoria(cbCategoria.getValue());   // o service valida se é nula

        Usuario executor = Sessao.getUsuarioLogado();
        String statusDesejado = cbStatus.getValue() == null ? RASCUNHO : cbStatus.getValue();
        boolean destaqueDesejado = chkDestaque.isSelected();

        boolean nova = noticiaEmEdicao == null;
        int id;
        String statusAtual;
        boolean destaqueAtual;

        try {
            if (nova) {
                serviceNoticia.cadastrar(executor, noticia);
                statusAtual = RASCUNHO;
                destaqueAtual = false;
                // o DAO não devolve o id gerado; só é preciso descobri-lo se a notícia não ficar como rascunho
                id = RASCUNHO.equals(statusDesejado) ? 0 : descobrirIdCadastrada(noticia, executor);
            } else {
                noticia.setId(noticiaEmEdicao.getId());
                serviceNoticia.atualizar(executor, noticia);
                id = noticiaEmEdicao.getId();
                statusAtual = noticiaEmEdicao.getStatus();
                destaqueAtual = noticiaEmEdicao.isDestaque();
            }
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
            return;
        }

        // a partir daqui o conteúdo já está salvo; falhas abaixo não podem duplicar a notícia
        try {
            if (id > 0) {
                aplicarSituacao(executor, id, statusAtual, destaqueAtual, statusDesejado, destaqueDesejado);
            }
        } catch (ValidacaoException e) {
            carregarNoticias();
            selecionarPorId(id);
            mostrarErro("Notícia salva, mas a situação não foi alterada: " + e.getMessage());
            return;
        }

        carregarNoticias();
        limparFormulario();
        mostrarSucesso(nova ? "Notícia cadastrada com sucesso!" : "Notícia atualizada com sucesso!");
    }

    @FXML
    private void aoClicarLimpar() {
        limparFormulario();
        esconderMensagem();
        txtTitulo.requestFocus();
    }

    // =====================================================
    // LISTA
    // =====================================================

    @FXML
    private void aoClicarFiltrar() {
        String termo = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        String status = cbFiltroStatus.getValue();

        filtradas.setPredicate(n -> {
            boolean porTitulo = termo.isEmpty() || n.getTitulo().toLowerCase().contains(termo);
            boolean porStatus = status == null || TODAS.equals(status) || status.equals(n.getStatus());
            return porTitulo && porStatus;
        });
    }

    @FXML
    private void aoClicarPublicar() {
        Noticia selecionada = selecionadaOuErro();
        if (selecionada != null) {
            executarAcao(selecionada, serviceNoticia::publicar, "Notícia publicada");
        }
    }

    @FXML
    private void aoClicarVoltarRascunho() {
        Noticia selecionada = selecionadaOuErro();
        if (selecionada != null) {
            executarAcao(selecionada, serviceNoticia::voltarParaRascunho, "Notícia voltou a rascunho");
        }
    }

    @FXML
    private void aoClicarArquivar() {
        Noticia selecionada = selecionadaOuErro();
        if (selecionada != null) {
            executarAcao(selecionada, serviceNoticia::arquivar, "Notícia arquivada");
        }
    }

    @FXML
    private void aoClicarAlternarDestaque() {
        Noticia selecionada = selecionadaOuErro();
        if (selecionada == null) {
            return;
        }

        boolean novoDestaque = !selecionada.isDestaque();
        executarAcao(selecionada,
                (executor, id) -> serviceNoticia.alterarDestaque(executor, id, novoDestaque),
                novoDestaque ? "Destaque ativado" : "Destaque removido");
    }

    private void configurarCombos() {
        cbCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Categoria categoria) {
                return categoria == null ? "" : categoria.getNome();
            }

            @Override
            public Categoria fromString(String texto) {
                return null;
            }
        });

        StringConverter<String> conversorStatus = new StringConverter<>() {
            @Override
            public String toString(String status) {
                return nomeStatus(status);
            }

            @Override
            public String fromString(String texto) {
                return null;
            }
        };

        cbStatus.setItems(FXCollections.observableArrayList(RASCUNHO, PUBLICADA, ARQUIVADA));
        cbStatus.setConverter(conversorStatus);

        cbFiltroStatus.setItems(FXCollections.observableArrayList(TODAS, RASCUNHO, PUBLICADA, ARQUIVADA));
        cbFiltroStatus.setConverter(conversorStatus);
        cbFiltroStatus.setValue(TODAS);

        // destaque só existe em notícia publicada
        cbStatus.valueProperty().addListener((obs, anterior, novo) -> {
            boolean publicada = PUBLICADA.equals(novo);
            chkDestaque.setDisable(!publicada);
            if (!publicada) {
                chkDestaque.setSelected(false);
            }
        });
    }

    private void configurarTabela() {
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCategoria() == null ? "" : c.getValue().getCategoria().getNome()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(nomeStatus(c.getValue().getStatus())));
        colDestaque.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isDestaque() ? "Sim" : "Não"));
        colData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getData_publicacao() == null
                        ? "—"
                        : c.getValue().getData_publicacao().format(FORMATO_DATA)));

        filtradas = new FilteredList<>(noticias, n -> true);
        SortedList<Noticia> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabelaNoticias.comparatorProperty());
        tabelaNoticias.setItems(ordenadas);

        tabelaNoticias.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionada) -> {
            if (selecionada != null) {
                preencherFormulario(selecionada);
            }
        });
    }

    private void carregarCategorias() {
        cbCategoria.setItems(FXCollections.observableArrayList(serviceCategoria.listar()));

        if (cbCategoria.getItems().isEmpty()) {
            mostrarErro("Cadastre ao menos uma categoria antes de criar notícias");
        }
    }

    private void carregarNoticias() {
        try {
            noticias.setAll(serviceNoticia.listarTodas(Sessao.getUsuarioLogado()));
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    // Carrega a notícia completa no formulário (relida pelo service, que confere a permissão).
    private void preencherFormulario(Noticia resumida) {
        try {
            Noticia noticia = serviceNoticia.visualizar(resumida.getId(), Sessao.getUsuarioLogado());

            noticiaEmEdicao = noticia;
            txtTitulo.setText(noticia.getTitulo());
            taResumo.setText(noticia.getResumo());
            taTexto.setText(noticia.getTexto());
            txtImagemCapa.setText(noticia.getImagem_capa() == null ? "" : noticia.getImagem_capa());
            selecionarCategoria(noticia.getCategoria());
            cbStatus.setValue(noticia.getStatus());
            chkDestaque.setSelected(noticia.isDestaque());
            lblTituloForm.setText("Editar notícia");
            esconderMensagem();
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void selecionarCategoria(Categoria categoria) {
        if (categoria == null) {
            cbCategoria.setValue(null);
            return;
        }

        Categoria encontrada = cbCategoria.getItems().stream()
                .filter(c -> c.getId() == categoria.getId())
                .findFirst()
                .orElse(null);
        cbCategoria.setValue(encontrada);
    }

    private void limparFormulario() {
        tabelaNoticias.getSelectionModel().clearSelection();
        noticiaEmEdicao = null;

        txtTitulo.clear();
        taResumo.clear();
        taTexto.clear();
        txtImagemCapa.clear();
        cbCategoria.getSelectionModel().clearSelection();
        cbCategoria.setValue(null);
        cbStatus.setValue(RASCUNHO);
        chkDestaque.setSelected(false);
        lblTituloForm.setText("Nova notícia");
    }

    // Leva a notícia da situação atual até a desejada, usando os métodos próprios do service.
    private void aplicarSituacao(Usuario executor, int id, String statusAtual, boolean destaqueAtual,
                                 String statusDesejado, boolean destaqueDesejado) throws ValidacaoException {
        boolean destaqueFinal = destaqueAtual;

        if (!statusDesejado.equals(statusAtual)) {
            switch (statusDesejado) {
                case PUBLICADA -> serviceNoticia.publicar(executor, id);
                case ARQUIVADA -> serviceNoticia.arquivar(executor, id);
                default -> serviceNoticia.voltarParaRascunho(executor, id);
            }
            // sair de PUBLICADA remove o destaque no service
            if (!PUBLICADA.equals(statusDesejado)) {
                destaqueFinal = false;
            }
        }

        if (PUBLICADA.equals(statusDesejado) && destaqueDesejado != destaqueFinal) {
            serviceNoticia.alterarDestaque(executor, id, destaqueDesejado);
        }
    }

    private int descobrirIdCadastrada(Noticia noticia, Usuario executor) throws ValidacaoException {
        if (noticia.getId() > 0) {
            return noticia.getId();
        }

        return serviceNoticia.listarTodas(executor).stream()
                .filter(n -> n.getTitulo().equals(noticia.getTitulo()))
                .mapToInt(Noticia::getId)
                .max()
                .orElseThrow(() -> new ValidacaoException(
                        "Notícia salva, mas não foi possível localizá-la para ajustar a situação"));
    }

    private Noticia selecionadaOuErro() {
        esconderMensagem();

        Noticia selecionada = tabelaNoticias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarErro("Selecione uma notícia na tabela");
        }
        return selecionada;
    }

    private void executarAcao(Noticia selecionada, AcaoNoticia acao, String sucesso) {
        try {
            acao.executar(Sessao.getUsuarioLogado(), selecionada.getId());

            carregarNoticias();
            selecionarPorId(selecionada.getId());   // recarrega o formulário com os dados novos
            mostrarSucesso(sucesso);
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void selecionarPorId(int id) {
        for (Noticia noticia : tabelaNoticias.getItems()) {
            if (noticia.getId() == id) {
                tabelaNoticias.getSelectionModel().select(noticia);
                tabelaNoticias.scrollTo(noticia);
                return;
            }
        }
    }

    private String nomeStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case TODAS -> "Todas as situações";
            case RASCUNHO -> "Rascunho";
            case PUBLICADA -> "Publicada";
            case ARQUIVADA -> "Arquivada";
            default -> status;
        };
    }

    private void mostrarErro(String mensagem) {
        exibirMensagem(mensagem, "mensagem-erro");
    }

    private void mostrarSucesso(String mensagem) {
        exibirMensagem(mensagem, "mensagem-ok");
    }

    private void exibirMensagem(String mensagem, String estilo) {
        lblMensagem.getStyleClass().removeAll("mensagem-erro", "mensagem-ok");
        lblMensagem.getStyleClass().add(estilo);
        lblMensagem.setText(mensagem);
        lblMensagem.setVisible(true);
        lblMensagem.setManaged(true);
    }

    private void esconderMensagem() {
        lblMensagem.setVisible(false);
        lblMensagem.setManaged(false);
    }
}
