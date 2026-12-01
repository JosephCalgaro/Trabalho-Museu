package me.implementacao.trabalhoimplementacao.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import me.implementacao.trabalhoimplementacao.model.Categoria;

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

    @FXML private void aoClicarMenuFeed() { }
    @FXML private void aoClicarMenuNoticias() { }
    @FXML private void aoClicarMenuCategorias() { }
    @FXML private void aoClicarMenuUsuarios() { }
    @FXML private void aoClicarMinhaConta() { }
    @FXML private void aoClicarSair() { }
    @FXML private void aoClicarBuscar() { }
    @FXML private void aoClicarLimparFiltros() { }
    @FXML private void aoClicarVoltarFeed() { }
}