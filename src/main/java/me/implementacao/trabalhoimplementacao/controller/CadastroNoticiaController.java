package me.implementacao.trabalhoimplementacao.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import me.implementacao.trabalhoimplementacao.model.Categoria;
import me.implementacao.trabalhoimplementacao.model.Noticia;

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

    @FXML private void aoClicarEscolherImagem() { }
    @FXML private void aoClicarSalvar() { }
    @FXML private void aoClicarLimpar() { }
    @FXML private void aoClicarFiltrar() { }
    @FXML private void aoClicarPublicar() { }
    @FXML private void aoClicarVoltarRascunho() { }
    @FXML private void aoClicarAlternarDestaque() { }
    @FXML private void aoClicarArquivar() { }
}