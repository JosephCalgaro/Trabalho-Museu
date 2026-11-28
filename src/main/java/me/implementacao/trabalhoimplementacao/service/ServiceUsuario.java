package me.implementacao.trabalhoimplementacao.service;


import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.model.Usuario;

public class ServiceUsuario {
    private final UsuarioDAO usuarioDAO;

    public ServiceUsuario(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public void cadastrar(Usuario usuario) throws ValidacaoException {
        if(usuario == null){
            throw new ValidacaoException("Usuario não encontrado");
        }

        if(usuario.getNome().isBlank()) {
            throw new ValidacaoException("Nome não informado");
        }

        if(usuario.getEmail().isBlank()) {
            throw new ValidacaoException("email não informado");
        }


    }
}
