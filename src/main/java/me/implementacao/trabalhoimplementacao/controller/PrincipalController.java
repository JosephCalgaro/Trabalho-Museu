package me.implementacao.trabalhoimplementacao.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import me.implementacao.trabalhoimplementacao.HelloApplication;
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
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Tela principal: menu lateral + área de conteúdo.
 * O controller só cuida de navegação, permissões de menu e do feed;
 * as regras de negócio e as verificações de perfil ficam nos services.
 */
public class PrincipalController {
    // Menu lateral
    @FXML private Label lblUsuario, lblPerfil;
    @FXML private Button btnMenuFeed, btnMenuNoticias, btnMenuCategorias,
            btnMenuUsuarios, btnMenuMinhaConta, btnSair;
    @FXML private StackPane areaConteudo;

    // Feed
    @FXML private VBox painelFeed, vboxFeed;
    @FXML private TextField txtBusca;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private Button btnBuscar, btnLimparFiltros;
    @FXML private Label lblVazio;
    @FXML private ScrollPane spFeed;

    // Leitura
    @FXML private VBox painelLeitura;
    @FXML private Button btnVoltarFeed;
    @FXML private Label lblCategoriaLeitura, lblTituloLeitura, lblMetaLeitura,
            lblResumoLeitura, lblTextoLeitura;
    @FXML private ImageView imgCapaLeitura;

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final double LARGURA_MINIATURA = 180;
    private static final double ALTURA_MINIATURA = 120;
    private static final double LARGURA_CAPA_LEITURA = 640;
    private static final String ESTILO_MENU_ATIVO = "botao-menu-ativo";

    private final Conexao conexao = new Conexao();
    private final ServiceUsuario serviceUsuario = new ServiceUsuario(new UsuarioDAO(conexao));
    private final ServiceCategoria serviceCategoria = new ServiceCategoria(new CategoriaDAO(conexao), serviceUsuario);
    private final ServiceNoticia serviceNoticia =
            new ServiceNoticia(new NoticiaDAO(conexao), new CategoriaDAO(conexao), serviceUsuario);

    private List<Button> botoesMenu;
    // as telas carregadas já têm padding próprio; o do feed é restaurado ao voltar
    private Insets paddingFeed;

    @FXML
    private void initialize() {
        if (!Sessao.estaLogado()) {
            // a tela só deve abrir com sessão; se chegar aqui sem login, volta ao login
            Platform.runLater(this::voltarParaLogin);
            return;
        }

        botoesMenu = List.of(btnMenuFeed, btnMenuNoticias, btnMenuCategorias, btnMenuUsuarios, btnMenuMinhaConta);
        paddingFeed = areaConteudo.getPadding();


        exibir(btnMenuNoticias, podeGerenciarNoticias());
        exibir(btnMenuCategorias, Sessao.isAdmin());
        exibir(btnMenuUsuarios, Sessao.isAdmin());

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

        mostrarFeed();
    }



    @FXML
    private void aoClicarMenuFeed() {
        mostrarFeed();
    }

    @FXML
    private void aoClicarMenuNoticias() {
        if (!podeGerenciarNoticias()) {
            alerta("Apenas editores e administradores podem gerenciar notícias");
            return;
        }
        mostrarTela("CadastroNoticia.fxml", btnMenuNoticias);
    }

    @FXML
    private void aoClicarMenuCategorias() {
        if (!Sessao.isAdmin()) {
            alerta("Apenas administradores podem gerenciar categorias");
            return;
        }
        mostrarTela("CadastroCategoria.fxml", btnMenuCategorias);
    }

    @FXML
    private void aoClicarMenuUsuarios() {
        if (!Sessao.isAdmin()) {
            alerta("Apenas administradores podem gerenciar usuários");
            return;
        }
        mostrarTela("CadastroUsuario.fxml", btnMenuUsuarios);
    }

    @FXML
    private void aoClicarMinhaConta() {
        mostrarTela("MinhaConta.fxml", btnMenuMinhaConta);
    }

    @FXML
    private void aoClicarSair() {
        Sessao.logout();
        voltarParaLogin();
    }



    @FXML
    private void aoClicarBuscar() {
        carregarFeed();
    }

    @FXML
    private void aoClicarLimparFiltros() {
        txtBusca.clear();
        cbCategoria.getSelectionModel().clearSelection();
        cbCategoria.setValue(null);
        carregarFeed();
    }

    @FXML
    private void aoClicarVoltarFeed() {
        exibir(painelLeitura, false);
        exibir(painelFeed, true);
    }

    private void mostrarFeed() {
        areaConteudo.setPadding(paddingFeed);
        areaConteudo.getChildren().setAll(painelFeed, painelLeitura);
        exibir(painelFeed, true);
        exibir(painelLeitura, false);

        marcarMenu(btnMenuFeed);
        atualizarCabecalho();
        carregarCategorias();   // podem ter mudado na tela de categorias
        carregarFeed();         // podem ter mudado na tela de notícias
    }

    private void carregarCategorias() {
        Categoria selecionada = cbCategoria.getValue();
        List<Categoria> categorias = serviceCategoria.listar();

        cbCategoria.setItems(FXCollections.observableArrayList(categorias));

        if (selecionada != null) {
            categorias.stream()
                    .filter(c -> c.getId() == selecionada.getId())
                    .findFirst()
                    .ifPresent(cbCategoria::setValue);
        }
    }

    // Combina palavra-chave e categoria. Sem nenhum filtro, mostra o feed completo.
    private void carregarFeed() {
        Categoria categoria = cbCategoria.getValue();
        String termo = txtBusca.getText();
        boolean semTermo = termo == null || termo.isBlank();

        try {
            List<Noticia> lista;

            if (semTermo && categoria != null) {
                lista = serviceNoticia.filtrarPorCategoria(categoria.getId());
            } else {
                // termo vazio devolve o feed completo
                lista = serviceNoticia.buscarPorPalavraChave(termo);

                if (categoria != null) {
                    lista = lista.stream()
                            .filter(n -> n.getCategoria().getId() == categoria.getId())
                            .toList();
                }
            }
            montarFeed(lista);
        } catch (ValidacaoException e) {
            alerta(e.getMessage());
        }
    }

    private void montarFeed(List<Noticia> lista) {
        vboxFeed.getChildren().clear();

        exibir(lblVazio, lista.isEmpty());

        for (Noticia noticia : lista) {
            vboxFeed.getChildren().add(criarCartao(noticia));
        }
        spFeed.setVvalue(0);
    }

    //Metodo visual para criação de um cartão para a noticia
    private Node criarCartao(Noticia noticia) {

        HBox selos = new HBox(8);
        selos.setAlignment(Pos.CENTER_LEFT);

        if (noticia.isDestaque()) {

            Label destaque = new Label("Destaque");
            destaque.getStyleClass().add("selo-destaque");
            selos.getChildren().add(destaque);
        }


        Label categoria = new Label(noticia.getCategoria().getNome());
        categoria.getStyleClass().add("selo-categoria");
        selos.getChildren().add(categoria);


        Label titulo = new Label(noticia.getTitulo());
        titulo.getStyleClass().add("noticia-titulo");
        titulo.setWrapText(true);


        Label meta = new Label(montarMeta(noticia));
        meta.getStyleClass().add("noticia-meta");


        Label resumo = new Label(noticia.getResumo());
        resumo.getStyleClass().add("noticia-resumo");
        resumo.setWrapText(true);


        Button ler = new Button("Ler notícia");
        ler.getStyleClass().add("botao-secundario");
        ler.setOnAction(e -> abrirLeitura(noticia));


        VBox conteudo = new VBox(8, selos, titulo, meta, resumo, ler);
        HBox.setHgrow(conteudo, Priority.ALWAYS);


        HBox cartao = new HBox(16, criarMiniatura(noticia.getImagem_capa()), conteudo);
        cartao.setPadding(new Insets(14));
        cartao.getStyleClass().add("cartao-noticia");
        if (noticia.isDestaque()) {
            cartao.getStyleClass().add("cartao-destaque");
        }
        cartao.setCursor(Cursor.HAND);
        cartao.setOnMouseClicked(e -> abrirLeitura(noticia));
        return cartao;
    }
    
    //Metodo de criação de miniatura de imagem
    private Node criarMiniatura(String caminho) {
        Image imagem = carregarImagem(caminho, LARGURA_MINIATURA);

        StackPane moldura = new StackPane();
        moldura.setMinSize(LARGURA_MINIATURA, ALTURA_MINIATURA);
        moldura.setPrefSize(LARGURA_MINIATURA, ALTURA_MINIATURA);
        moldura.setMaxSize(LARGURA_MINIATURA, ALTURA_MINIATURA);

        if (imagem != null) {
            ImageView view = new ImageView(imagem);
            view.setFitWidth(LARGURA_MINIATURA);
            view.setFitHeight(ALTURA_MINIATURA);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            moldura.getChildren().add(view);
        } else {
            Label semCapa = new Label("Sem capa");
            semCapa.getStyleClass().add("sem-capa");
            semCapa.setAlignment(Pos.CENTER);
            semCapa.setMaxWidth(Double.MAX_VALUE);
            semCapa.setMaxHeight(Double.MAX_VALUE);
            moldura.getChildren().add(semCapa);
        }
        return moldura;
    }


    private void abrirLeitura(Noticia resumida) {
        try {
            // o service relê a notícia do banco e confere se o usuário pode vê-la
            Noticia noticia = serviceNoticia.visualizar(resumida.getId(), Sessao.getUsuarioLogado());

            lblCategoriaLeitura.setText(noticia.getCategoria().getNome());
            lblTituloLeitura.setText(noticia.getTitulo());
            lblMetaLeitura.setText(montarMeta(noticia));
            lblResumoLeitura.setText(noticia.getResumo());
            lblTextoLeitura.setText(noticia.getTexto());

            Image capa = carregarImagem(noticia.getImagem_capa(), LARGURA_CAPA_LEITURA);
            imgCapaLeitura.setImage(capa);
            exibir(imgCapaLeitura, capa != null);

            // volta a rolagem ao topo (o ScrollPane da leitura não tem fx:id)
            if (painelLeitura.lookup(".scroll-pane") instanceof ScrollPane rolagem) {
                rolagem.setVvalue(0);
            }

            exibir(painelFeed, false);
            exibir(painelLeitura, true);
        } catch (ValidacaoException e) {
            alerta(e.getMessage());
            carregarFeed();
        }
    }

    // Carrega uma outra tela (notícias, categorias, usuários, conta) na área de conteúdo.
    private void mostrarTela(String fxml, Button botaoMenu) {
        try {
            Parent tela = new FXMLLoader(HelloApplication.class.getResource(fxml)).load();

            areaConteudo.setPadding(Insets.EMPTY);
            areaConteudo.getChildren().setAll(tela);

            marcarMenu(botaoMenu);
            atualizarCabecalho();
        } catch (IOException e) {
            alerta("Não foi possível abrir a tela");
            e.printStackTrace();
        }
    }

    private void voltarParaLogin() {
        try {
            Parent raiz = new FXMLLoader(HelloApplication.class.getResource("Login.fxml")).load();

            Stage stage = (Stage) btnSair.getScene().getWindow();
            stage.setScene(new Scene(raiz));
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            alerta("Não foi possível voltar para a tela de login");
            e.printStackTrace();
        }
    }

    private void marcarMenu(Button ativo) {
        for (Button botao : botoesMenu) {
            botao.getStyleClass().remove(ESTILO_MENU_ATIVO);
        }
        ativo.getStyleClass().add(ESTILO_MENU_ATIVO);
    }

    // Relê a sessão: a tela Minha conta pode ter mudado nome ou e-mail.
    private void atualizarCabecalho() {
        Usuario logado = Sessao.getUsuarioLogado();
        if (logado == null) {
            return;
        }
        lblUsuario.setText(logado.getNome());
        lblPerfil.setText(formatarPerfil(logado.getPerfil()));
    }

    private boolean podeGerenciarNoticias() {
        return Sessao.isAdmin() || Sessao.isEditor();
    }

    private String formatarPerfil(String perfil) {
        if (perfil == null || perfil.isEmpty()) {
            return "";
        }
        return perfil.charAt(0) + perfil.substring(1).toLowerCase();
    }

    private String montarMeta(Noticia noticia) {
        String autor = noticia.getAutor() != null ? noticia.getAutor().getNome() : "autor desconhecido";

        if (noticia.getData_publicacao() == null) {
            return "Por " + autor;
        }
        return "Por " + autor + " · " + noticia.getData_publicacao().format(FORMATO_DATA);
    }

    /** Aceita URL ou caminho de arquivo local. Devolve null se não houver imagem utilizável. */
    private Image carregarImagem(String caminho, double largura) {
        if (caminho == null || caminho.isBlank()) {
            return null;
        }

        try {
            String url;

            if (caminho.startsWith("http://") || caminho.startsWith("https://") || caminho.startsWith("file:")) {
                url = caminho;
            } else {
                File arquivo = new File(caminho);
                if (!arquivo.isFile()) {
                    return null;
                }
                url = arquivo.toURI().toString();
            }
            return new Image(url, largura, 0, true, true, true);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void exibir(Node no, boolean visivel) {
        no.setVisible(visivel);
        no.setManaged(visivel);
    }

    private void alerta(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensagem, ButtonType.OK);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
