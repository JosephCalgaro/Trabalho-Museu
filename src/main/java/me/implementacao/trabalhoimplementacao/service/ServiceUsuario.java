package me.implementacao.trabalhoimplementacao.service;


import me.implementacao.trabalhoimplementacao.dao.UsuarioDAO;
import me.implementacao.trabalhoimplementacao.model.Usuario;
import me.implementacao.trabalhoimplementacao.util.SenhaUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;


public class ServiceUsuario {
    private static final String ADMINISTRADOR = "ADMINISTRADOR";
    private static final String EDITOR = "EDITOR";
    private static final String LEITOR = "LEITOR";

    // Limite do BCrypt
    private static final int SENHA_MAX_BYTES = 72;

    private final UsuarioDAO usuarioDAO;

    public ServiceUsuario(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    // =====================================================
    // AUTENTICAÇÃO
    // =====================================================

    /**
     * Autentica o usuário. Em caso de sucesso devolve o usuário (sem o hash da senha).
     * A mensagem é a mesma para e-mail inexistente e senha errada, para não revelar quais e-mails existem.
     */
    public Usuario login(String email, String senha) throws ValidacaoException {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new ValidacaoException("Informe e-mail e senha");
        }

        Usuario usuario = usuarioDAO.buscarPorEmail(email.trim().toLowerCase());

        if (usuario == null || !senhaConfere(senha, usuario.getSenha_hash())) {
            throw new ValidacaoException("E-mail ou senha inválidos");
        }

        if (!usuario.isAtivo()) {
            throw new ValidacaoException("Usuário desativado. Procure um administrador");
        }

        usuario.setSenha_hash(null);
        return usuario;
    }

    // =====================================================
    // CADASTRO
    // =====================================================

    /**
     * Cadastro com o perfil que vier no objeto.
     * Não use direto em tela pública: use cadastrarLeitor (público) ou cadastrarPorAdministrador.
     */
    public void cadastrar(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Dados do usuário não encontrado");
        }

        usuario.setNome(validarNome(usuario.getNome()));
        usuario.setEmail(validarEmail(usuario.getEmail()));

        // a senha em texto puro chega no campo senha_hash e é substituída pelo hash antes de salvar
        String senha = usuario.getSenha_hash();
        validarSenha(senha);

        validarPerfil(usuario.getPerfil());

        // Validação de unicidade de email
        if (usuarioDAO.buscarPorEmail(usuario.getEmail()) != null) {
            throw new ValidacaoException("E-mail já cadastrado");
        }

        usuario.setSenha_hash(SenhaUtil.gerarHash(senha));
        usuario.setAtivo(true);

        if (!usuarioDAO.inserir(usuario)) {
            throw new ValidacaoException("Usuario não foi inserido");
        }
    }

    /** Cadastro público (tela de cadastro): o perfil é sempre LEITOR, ignorando o que vier no objeto. */
    public void cadastrarLeitor(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Dados do usuário não encontrado");
        }
        usuario.setPerfil(LEITOR);
        cadastrar(usuario);
    }

    /** Cadastro de qualquer perfil (ex.: criar um EDITOR); só administrador pode. */
    public void cadastrarPorAdministrador(Usuario executor, Usuario novo) throws ValidacaoException {
        exigirAdministrador(executor);
        cadastrar(novo);
    }

    // =====================================================
    // EDIÇÃO DOS PRÓPRIOS DADOS
    // =====================================================

    /**
     * Atualiza nome e e-mail do próprio usuário. O perfil nunca muda por aqui.
     * Devolve o usuário atualizado para a tela renovar a sessão.
     */
    public Usuario atualizarDadosProprios(Usuario logado, String novoNome, String novoEmail) throws ValidacaoException {
        Usuario atual = carregarAtivo(logado);

        String nome = validarNome(novoNome);
        String email = validarEmail(novoEmail);

        if (!email.equals(atual.getEmail())) {
            Usuario existente = usuarioDAO.buscarPorEmail(email);
            if (existente != null && existente.getId() != atual.getId()) {
                throw new ValidacaoException("E-mail já cadastrado");
            }
        }

        atual.setNome(nome);
        atual.setEmail(email);

        if (!usuarioDAO.atualizar(atual)) {
            throw new ValidacaoException("Não foi possível atualizar os dados");
        }

        atual.setSenha_hash(null);
        return atual;
    }

    public void alterarSenha(Usuario logado, String senhaAtual, String novaSenha) throws ValidacaoException {
        Usuario atual = carregarAtivo(logado);

        if (senhaAtual == null || senhaAtual.isEmpty() || !senhaConfere(senhaAtual, atual.getSenha_hash())) {
            throw new ValidacaoException("Senha atual incorreta");
        }

        validarSenha(novaSenha);

        if (novaSenha.equals(senhaAtual)) {
            throw new ValidacaoException("A nova senha deve ser diferente da atual");
        }

        if (!usuarioDAO.atualizarSenha(atual.getId(), SenhaUtil.gerarHash(novaSenha))) {
            throw new ValidacaoException("Não foi possível alterar a senha");
        }
    }

    // =====================================================
    // GESTÃO DE USUÁRIOS (ADMINISTRADOR)
    // =====================================================

    public List<Usuario> listar(Usuario executor) throws ValidacaoException {
        exigirAdministrador(executor);

        List<Usuario> usuarios = usuarioDAO.listar();
        for (Usuario u : usuarios) {
            u.setSenha_hash(null);
        }
        return usuarios;
    }

    public void ativar(Usuario executor, int idAlvo) throws ValidacaoException {
        exigirAdministrador(executor);

        if (usuarioDAO.buscarPorId(idAlvo) == null) {
            throw new ValidacaoException("Usuário não encontrado");
        }

        if (!usuarioDAO.ativar(idAlvo)) {
            throw new ValidacaoException("Não foi possível ativar o usuário");
        }
    }

    public void desativar(Usuario executor, int idAlvo) throws ValidacaoException {
        Usuario admin = exigirAdministrador(executor);

        if (admin.getId() == idAlvo) {
            throw new ValidacaoException("Você não pode desativar a própria conta");
        }

        if (usuarioDAO.buscarPorId(idAlvo) == null) {
            throw new ValidacaoException("Usuário não encontrado");
        }

        if (!usuarioDAO.excluir(idAlvo)) {
            throw new ValidacaoException("Não foi possível desativar o usuário");
        }
    }



    /** Relê o usuário do banco, não confia no objeto que veio da tela. */
    Usuario carregarAtivo(Usuario usuario) throws ValidacaoException {
        if (usuario == null) {
            throw new ValidacaoException("Usuário não autenticado");
        }

        Usuario atual = usuarioDAO.buscarPorId(usuario.getId());

        if (atual == null) {
            throw new ValidacaoException("Usuário não encontrado");
        }
        if (!atual.isAtivo()) {
            throw new ValidacaoException("Usuário desativado");
        }
        return atual;
    }

    /** Libera ações da equipe do museu (EDITOR ou ADMINISTRADOR).*/
    Usuario exigirEditorOuAdministrador(Usuario executor) throws ValidacaoException {
        Usuario atual = carregarAtivo(executor);

        if (!ADMINISTRADOR.equals(atual.getPerfil()) && !EDITOR.equals(atual.getPerfil())) {
            throw new ValidacaoException("Apenas editores e administradores podem executar esta ação");
        }
        return atual;
    }


    Usuario exigirAdministrador(Usuario executor) throws ValidacaoException {
        Usuario atual = carregarAtivo(executor);

        if (!ADMINISTRADOR.equals(atual.getPerfil())) {
            throw new ValidacaoException("Apenas administradores podem executar esta ação");
        }
        return atual;
    }

    private boolean senhaConfere(String senha, String hash) {
        // o BCrypt rejeita senhas acima de 72 bytes então nesse caso a senha simplesmente não confere
        if (senha.getBytes(StandardCharsets.UTF_8).length > SENHA_MAX_BYTES) {
            return false;
        }
        return SenhaUtil.verificarSenha(senha, hash);
    }

    private String validarNome(String nome) throws ValidacaoException {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Nome não informado");
        }

        String nomeFormatado = nome.trim();

        if (nomeFormatado.length() > 100) {
            throw new ValidacaoException("Nome muito longo, mantenha abaixo de 100 caracteres");
        }
        return nomeFormatado;
    }

    private String validarEmail(String email) throws ValidacaoException {
        if (email == null || email.isBlank()) {
            throw new ValidacaoException("E-mail não informado");
        }

        String emailFormatado = email.trim().toLowerCase();

        if (!emailFormatado.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            throw new ValidacaoException("Formato de e-mail inválido");
        }

        if (emailFormatado.length() > 150) {
            throw new ValidacaoException("E-mail muito longo, mantenha abaixo de 150 caracteres");
        }
        return emailFormatado;
    }

    private void validarSenha(String senha) throws ValidacaoException {
        if (senha == null || senha.isBlank()) {
            throw new ValidacaoException("Informe uma senha");
        }

        if (senha.length() < 8) {
            throw new ValidacaoException("Senha deve ter no mínimo 8 caracteres");
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length > SENHA_MAX_BYTES) {
            throw new ValidacaoException("Senha deve ter no máximo 72 caracteres");
        }

        if (senha.contains(" ") || senha.contains("´") || senha.contains("`") || senha.contains("^")) {
            throw new ValidacaoException("Senha não pode possuir espaços em branco, ´, ` ou ^");
        }

        if (!senha.matches(".*[@#$%\\-_].*")) {
            throw new ValidacaoException("Senha deve possuir ao menos um caractere especial (@, #, $, %, - ou _)");
        }
    }

    //Validação de perfil apenas para dados presentes no banco de dados
    private void validarPerfil(String perfil) throws ValidacaoException {
        if (perfil == null || perfil.isBlank()
                || !(perfil.equals(ADMINISTRADOR) || perfil.equals(EDITOR) || perfil.equals(LEITOR))) {
            throw new ValidacaoException("Perfil do usuário não informado ou não permitido");
        }
    }
}
