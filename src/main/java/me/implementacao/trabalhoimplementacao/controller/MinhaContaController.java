package me.implementacao.trabalhoimplementacao.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MinhaContaController {
    @FXML private TextField txtNome, txtEmail;
    @FXML private Label lblPerfilConta, lblMensagemDados, lblMensagemSenha;
    @FXML private Button btnSalvarDados, btnAlterarSenha;
    @FXML private PasswordField pfSenhaAtual, pfNovaSenha, pfConfirmarNovaSenha;

    @FXML private void aoClicarSalvarDados() { }
    @FXML private void aoClicarAlterarSenha() { }
}