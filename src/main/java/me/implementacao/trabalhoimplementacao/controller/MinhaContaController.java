package me.implementacao.trabalhoimplementacao.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import me.implementacao.trabalhoimplementacao.model.Usuario;
import me.implementacao.trabalhoimplementacao.service.ValidacaoException;
import me.implementacao.trabalhoimplementacao.util.Sessao;
import me.implementacao.trabalhoimplementacao.conexao.Conexao;
import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.service.ServiceUsuario;

public class MinhaContaController {
    @FXML private TextField txtNome, txtEmail;
    @FXML private Label lblPerfilConta, lblMensagemDados, lblMensagemSenha;
    @FXML private Button btnSalvarDados, btnAlterarSenha;
    @FXML private PasswordField pfSenhaAtual, pfNovaSenha, pfConfirmarNovaSenha;

    private final ServiceUsuario serviceUsuario = new ServiceUsuario(new UsuarioDAO(new Conexao()));


    @FXML
    private void initialize() {
        Usuario usuario = Sessao.getUsuarioLogado();

        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());

        lblPerfilConta.setText(usuario.getPerfil());

        esconder(lblMensagemDados);
        esconder(lblMensagemSenha);
    }

    private void esconder(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    @FXML private void aoClicarSalvarDados() {
        esconder(lblMensagemDados);

        try {
            Usuario atualizado = serviceUsuario.atualizarDadosProprios(
                    Sessao.getUsuarioLogado(),
                    txtNome.getText(),
                    txtEmail.getText()
            );

            Sessao.login(atualizado);

            txtNome.setText(atualizado.getNome());
            txtEmail.setText(atualizado.getEmail());
            mostrarSucesso(lblMensagemDados, "Dados atualizados com sucesso!");
        } catch (ValidacaoException e) {
            mostrarErro(lblMensagemDados, e.getMessage());
        }
    }

    private void mostrarErro(Label label, String mensagem) {
        exibirMensagem(label, mensagem, "mensagem-erro");
    }

    private void mostrarSucesso(Label label, String mensagem) {
        exibirMensagem(label, mensagem, "mensagem-ok");
    }

    private void exibirMensagem(Label label, String mensagem, String estilo) {
        label.getStyleClass().removeAll("mensagem-erro", "mensagem-ok");
        label.getStyleClass().add(estilo);
        label.setText(mensagem);
        label.setVisible(true);
        label.setManaged(true);
    }

    @FXML private void aoClicarAlterarSenha() {
        esconder(lblMensagemSenha);

        try {
            if (!pfNovaSenha.getText().equals(pfConfirmarNovaSenha.getText())) {
                throw new ValidacaoException(
                        "A confirmação da senha não corresponde."
                );
            }

            serviceUsuario.alterarSenha(
                    Sessao.getUsuarioLogado(),
                    pfSenhaAtual.getText(),
                    pfNovaSenha.getText()
            );

            pfSenhaAtual.clear();
            pfNovaSenha.clear();
            pfConfirmarNovaSenha.clear();
            mostrarSucesso(lblMensagemSenha, "Senha alterada com sucesso!");
        } catch (ValidacaoException e) {
            mostrarErro(lblMensagemSenha, e.getMessage());
        }
    }
}