package br.com.brasiltravel.brasiltravel.model;

/**
 * Subdocumento (padrao "referencia estendida"): copia apenas os dados do cliente que a solicitacao
 * precisa exibir (id, nome e e-mail). Nao guarda CPF nem senha_hash de proposito.
 * Atualizado por SincronizacaoService quando o cliente edita o perfil.
 */
public class UsuarioResumo {

    private Long idUsuario;
    private String nome;
    private String email;

    public UsuarioResumo() {
    }

    public UsuarioResumo(Long idUsuario, String nome, String email) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.email = email;
    }

    public static UsuarioResumo de(Usuario usuario) {
        return new UsuarioResumo(usuario.getIdUsuario(), usuario.getNome(), usuario.getEmail());
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
