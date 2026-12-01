package me.implementacao.trabalhoimplementacao.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import me.implementacao.trabalhoimplementacao.HelloApplication;
import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.model.Usuario;
import me.implementacao.trabalhoimplementacao.service.ServiceUsuario;
import me.implementacao.trabalhoimplementacao.service.ValidacaoException;
import me.implementacao.trabalhoimplementacao.util.Sessao;

import java.io.IOException;

public class CadastroUsuarioController {
    // Formulário
    @FXML
    private Label lblTitulo, lblSubtitulo, lblTituloForm, lblMensagem;
    @FXML private TextField txtNome, txtEmail;
    @FXML private PasswordField pfSenha, pfConfirmarSenha;
    @FXML private ComboBox<String> cbPerfil;
    @FXML private CheckBox chkAtivo;
    @FXML private VBox boxPerfil;
    @FXML private Button btnVoltarLogin, btnSalvar, btnLimpar;

    // Lista
    @FXML private VBox painelLista;
    @FXML private TextField txtFiltro;
    @FXML private Button btnAlternarAtivo;
    @FXML private TableView<Usuario> tabelaUsuarios;
    @FXML private TableColumn<Usuario, String> colNome, colEmail, colPerfil, colAtivo;

    private static final String PERFIL_PADRAO = "LEITOR";

    private final ServiceUsuario serviceUsuario = new ServiceUsuario(new UsuarioDAO(new Conexao()));
    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();

    private boolean modoAdmin;

    @FXML
    private void initialize() {
        modoAdmin = Sessao.isAdmin();

        cbPerfil.setItems(FXCollections.observableArrayList("ADMINISTRADOR", "EDITOR", "LEITOR"));
        cbPerfil.setValue(PERFIL_PADRAO);

        if (modoAdmin) {
            configurarTabela();
            carregarUsuarios();
        } else {
            configurarModoPublico();
        }
    }


    @FXML
    private void aoClicarVoltarLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("Login.fxml"));
            Parent raiz = loader.load();

            Stage stage = (Stage) btnVoltarLogin.getScene().getWindow();
            stage.setScene(new Scene(raiz));
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            mostrarErro("Não foi possível voltar para a tela de login");
            e.printStackTrace();
        }
    }

    @FXML
    private void aoClicarSalvar() {
        esconderMensagem();

        String senha = pfSenha.getText();
        if (!senha.equals(pfConfirmarSenha.getText())) {
            mostrarErro("As senhas não conferem");
            pfConfirmarSenha.clear();
            return;
        }

        Usuario novo = new Usuario();
        novo.setNome(txtNome.getText());
        novo.setEmail(txtEmail.getText());

        novo.setSenha_hash(senha);

        try {
            if (modoAdmin) {
                cadastrarComoAdministrador(novo);
            } else {
                serviceUsuario.cadastrarLeitor(novo);
                limparCampos();
                mostrarSucesso("Conta criada com sucesso! Volte ao login para entrar.");
            }
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarLimpar() {
        limparCampos();
        esconderMensagem();
    }

    @FXML
    private void aoClicarAlternarAtivo() {
        esconderMensagem();

        Usuario selecionado = tabelaUsuarios.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarErro("Selecione um usuário na tabela");
            return;
        }

        try {
            Usuario admin = Sessao.getUsuarioLogado();

            if (selecionado.isAtivo()) {
                serviceUsuario.desativar(admin, selecionado.getId());
                mostrarSucesso("Usuário desativado");
            } else {
                serviceUsuario.ativar(admin, selecionado.getId());
                mostrarSucesso("Usuário ativado");
            }
            carregarUsuarios();
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }


    private void cadastrarComoAdministrador(Usuario novo) throws ValidacaoException {
        String perfil = cbPerfil.getValue();
        if (perfil == null) {
            throw new ValidacaoException("Selecione o perfil de acesso");
        }
        novo.setPerfil(perfil);

        Usuario admin = Sessao.getUsuarioLogado();
        String email = novo.getEmail() == null ? "" : novo.getEmail().trim().toLowerCase();
        boolean manterAtivo = chkAtivo.isSelected();

        serviceUsuario.cadastrarPorAdministrador(admin, novo);

        // o service sempre cadastra como ativo
        carregarUsuarios();
        if (!manterAtivo) {
            for (Usuario u : usuarios) {
                if (u.getEmail().equalsIgnoreCase(email)) {
                    serviceUsuario.desativar(admin, u.getId());
                    break;
                }
            }
            carregarUsuarios();
        }

        limparCampos();
        mostrarSucesso("Usuário cadastrado com sucesso");
    }

    private void configurarModoPublico() {
        esconder(painelLista);
        esconder(boxPerfil);
        esconder(chkAtivo);

        btnVoltarLogin.setVisible(true);
        btnVoltarLogin.setManaged(true);

        lblTitulo.setText("Criar conta");
        lblSubtitulo.setText("Cadastre-se para acompanhar as notícias do museu.");
        lblTituloForm.setText("Seus dados");
        btnSalvar.setText("Criar conta");
    }

    private void configurarTabela() {
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colPerfil.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPerfil()));
        colAtivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAtivo() ? "Ativo" : "Inativo"));

        FilteredList<Usuario> filtrados = new FilteredList<>(usuarios, u -> true);
        txtFiltro.textProperty().addListener((obs, antigo, novo) -> {
            String termo = novo == null ? "" : novo.trim().toLowerCase();
            filtrados.setPredicate(u -> termo.isEmpty()
                    || u.getNome().toLowerCase().contains(termo)
                    || u.getEmail().toLowerCase().contains(termo));
        });

        SortedList<Usuario> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabelaUsuarios.comparatorProperty());
        tabelaUsuarios.setItems(ordenados);
    }

    private void carregarUsuarios() {
        try {
            usuarios.setAll(serviceUsuario.listar(Sessao.getUsuarioLogado()));
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void limparCampos() {
        txtNome.clear();
        txtEmail.clear();
        pfSenha.clear();
        pfConfirmarSenha.clear();
        cbPerfil.setValue(PERFIL_PADRAO);
        chkAtivo.setSelected(true);
    }

    private void esconder(Node no) {
        no.setVisible(false);
        no.setManaged(false);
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
        esconder(lblMensagem);
    }
}
