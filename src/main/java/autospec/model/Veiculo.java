package autospec.model;

// Entidade da tabela veiculo (tabela "pai").
public class Veiculo {

    private int id;
    private String marca;
    private String modelo;
    private String versao;
    private int ano;
    private String furacao;

    public Veiculo() {
    }

    public Veiculo(String marca, String modelo, String versao, int ano, String furacao) {
        this.marca = marca;
        this.modelo = modelo;
        this.versao = versao;
        this.ano = ano;
        this.furacao = furacao;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getVersao() { return versao; }
    public void setVersao(String versao) { this.versao = versao; }

    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }

    public String getFuracao() { return furacao; }
    public void setFuracao(String furacao) { this.furacao = furacao; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s %s | ano %d | furacao %s", id, marca, modelo, versao, ano, furacao);
    }
}
