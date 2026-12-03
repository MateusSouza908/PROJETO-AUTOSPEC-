package autospec.controller;

// Resposta padrao das operacoes de cadastrar, atualizar e excluir:
// diz se deu certo e qual mensagem mostrar ao usuario.
public class Resultado {

    private final boolean sucesso;
    private final String mensagem;

    private Resultado(boolean sucesso, String mensagem) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
    }

    public static Resultado ok(String mensagem) {
        return new Resultado(true, mensagem);
    }

    public static Resultado erro(String mensagem) {
        return new Resultado(false, mensagem);
    }

    public boolean isSucesso() { return sucesso; }
    public String getMensagem() { return mensagem; }
}
