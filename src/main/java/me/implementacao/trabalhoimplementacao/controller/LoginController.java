package me.implementacao.trabalhoimplementacao.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import me.implementacao.trabalhoimplementacao.HelloApplication;
import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.model.Usuario;
import me.implementacao.trabalhoimplementacao.service.ServiceUsuario;
import me.implementacao.trabalhoimplementacao.service.ValidacaoException;
import me.implementacao.trabalhoimplementacao.util.Sessao;

import java.io.IOException;

public class LoginController {
    @FXML
    public TextField txtEmail;
    
    @FXML
    public PasswordField pfSenha;
    
    @FXML
    public Label lblErro;
    
    @FXML
    public Button btnEntrar;

    @FXML
    public Button btnCriarConta;

    private final ServiceUsuario serviceUsuario = new ServiceUsuario(new UsuarioDAO((new Conexao())));

    public void aoClicarEntrar(ActionEvent actionEvent) {
        esconderErro();

        try{
            Usuario usuario = serviceUsuario.login(txtEmail.getText(), pfSenha.getText());
            Sessao.login(usuario);
            trocarTela("Principal.fxml");
        } catch (ValidacaoException e) {
            mostrarErro(e.getMessage());
            pfSenha.clear();
        }  catch (IOException e){
            Sessao.logout();
            mostrarErro("Não foi possivel abrir a tela principal");
            e.printStackTrace();
        }
    }

    public void aoClicarCriarConta(ActionEvent actionEvent) {
        try{
            trocarTela("CadastroUsuario.fxml");
        } catch (IOException e){
            mostrarErro("Não foi possivel abrir a tela de cadastro");
            e.printStackTrace();
        }
    }


    private void trocarTela(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        Parent raiz = loader.load();

        Stage stage = (Stage) btnEntrar.getScene().getWindow();
        stage.setScene(new Scene(raiz));
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void mostrarErro(String mensagem){
        lblErro.setText(mensagem);
        lblErro.setVisible(true);
        lblErro.setManaged(true);
    }

    private void esconderErro(){
        lblErro.setVisible(false);
        lblErro.setManaged(false);
    }
}
