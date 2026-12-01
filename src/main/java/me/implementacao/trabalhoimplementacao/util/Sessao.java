package me.implementacao.trabalhoimplementacao.util;

import me.implementacao.trabalhoimplementacao.model.Usuario;

public class Sessao {
    private static Usuario usuarioLogado;

    private Sessao() {
    }

    public static void login(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static void logout(){
        usuarioLogado = null;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static boolean estaLogado(){
        return  usuarioLogado != null;
    }


    // esta validação da seguinte forma evita erro NullPointerException
    public static boolean isAdmin(){
        return estaLogado() && "ADMINISTRADOR".equals(usuarioLogado.getPerfil());
    }

    public static boolean isEditor(){
        return estaLogado() && "EDITOR".equals(usuarioLogado.getPerfil());
    }

    public static boolean isLeitor(){
        return estaLogado() && "LEITOR".equals(usuarioLogado.getPerfil());
    }
}
