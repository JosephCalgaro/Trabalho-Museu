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

    public static boolean isAdmin(){
        if(!estaLogado()){
            return false;
        }
        if(usuarioLogado.getPerfil().equals("ADMINISTRADOR")){
            return true;
        }
        return false;

    }

    public static boolean isEditor(){
        if(!estaLogado()){
            return false;
        }

        if(usuarioLogado.getPerfil().equals("EDITOR")){
            return true;
        }
        return false;
    }

    public static boolean isLeitor(){
        if(!estaLogado()){
            return false;
        }

        if(usuarioLogado.getPerfil().equals("LEITOR")){
            return true;
        }
        return false;
    }
}
