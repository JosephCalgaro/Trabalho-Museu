package me.implementacao.trabalhoimplementacao.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.service.ValidacaoException;
import me.implementacao.trabalhoimplementacao.util.Sessao;
import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.dao.CategoriaDAO;
import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.service.ServiceCategoria;
import me.implementacao.trabalhoimplementacao.service.ServiceUsuario;

public class CadastroCategoriaController {

    @FXML private Label lblTituloForm, lblMensagem;
    @FXML private TextField txtNome;
    @FXML private Button btnSalvar, btnNova, btnExcluir;
    @FXML private TableView<Categoria> tabelaCategorias;
    @FXML private TableColumn<Categoria, Integer> colId;
    @FXML private TableColumn<Categoria, String> colNome;

    private final ServiceCategoria serviceCategoria = new ServiceCategoria(
            new CategoriaDAO(new Conexao()),
            new ServiceUsuario(new UsuarioDAO(new Conexao()))
    );
    private final ObservableList<Categoria> categorias = FXCollections.observableArrayList();
    private Categoria categoriaEmEdicao;


    @FXML
    private void initialize() {
        colId.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getId()).asObject());

        colNome.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getNome()));

        tabelaCategorias.setItems(categorias);

        tabelaCategorias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionada) -> {
                    if (selecionada == null) {
                        return;
                    }

                    categoriaEmEdicao = selecionada;
                    txtNome.setText(selecionada.getNome());
                    lblTituloForm.setText("Editar categoria");
                    esconderMensagem();
                });

        esconderMensagem();
        carregarCategorias();
    }

    private void carregarCategorias() {
        categorias.setAll(serviceCategoria.listar());
    }

    private void limparFormulario() {
        tabelaCategorias.getSelectionModel().clearSelection();
        categoriaEmEdicao = null;
        txtNome.clear();
        lblTituloForm.setText("Nova categoria");
    }

    private void esconderMensagem() {
        lblMensagem.setVisible(false);
        lblMensagem.setManaged(false);
    }

    @FXML
    private void aoClicarSalvar() {
        esconderMensagem();

        try {
            Categoria categoria = new Categoria();
            categoria.setNome(txtNome.getText());

            if (categoriaEmEdicao == null) {
                serviceCategoria.cadastrar(
                        Sessao.getUsuarioLogado(),
                        categoria
                );
            } else {
                categoria.setId(categoriaEmEdicao.getId());

                serviceCategoria.atualizar(
                        Sessao.getUsuarioLogado(),
                        categoria
                );
            }

            carregarCategorias();
            limparFormulario();
            mostrarSucesso("Categoria salva com sucesso!");
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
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

    @FXML
    private void aoClicarNova() {
        limparFormulario();
        esconderMensagem();
        txtNome.requestFocus();
    }

    @FXML
    private void aoClicarExcluir() {
        esconderMensagem();

        Categoria selecionada = tabelaCategorias.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            mostrarErro("Selecione uma categoria na tabela.");
            return;
        }

        try {
            serviceCategoria.excluir(
                    Sessao.getUsuarioLogado(),
                    selecionada.getId()
            );

            carregarCategorias();
            limparFormulario();
            mostrarSucesso("Categoria excluída com sucesso!");
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
        }
    }
}


