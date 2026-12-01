package me.implementacao.trabalhoimplementacao.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import me.implementacao.trabalhoimplementacao.model.Categoria;

public class CadastroCategoriaController {
    @FXML private Label lblTituloForm, lblMensagem;
    @FXML private TextField txtNome;
    @FXML private Button btnSalvar, btnNova, btnExcluir;

    @FXML private TableView<Categoria> tabelaCategorias;
    @FXML private TableColumn<Categoria, Integer> colId;
    @FXML private TableColumn<Categoria, String> colNome;

    @FXML private void aoClicarSalvar() { }
    @FXML private void aoClicarNova() { }
    @FXML private void aoClicarExcluir() { }
}