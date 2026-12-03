package autospec.model;

// Entidade da tabela compatibilidade (tabela "filha": liga um veiculo a um produto).
public class Compatibilidade {

    private int id;
    private int idVeiculo;
    private int idProduto;
    private String produto; // descricao do produto, preenchida pelo JOIN na hora de listar

    public Compatibilidade() {
    }

    public Compatibilidade(int idVeiculo, int idProduto) {
        this.idVeiculo = idVeiculo;
        this.idProduto = idProduto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdVeiculo() { return idVeiculo; }
    public void setIdVeiculo(int idVeiculo) { this.idVeiculo = idVeiculo; }

    public int getIdProduto() { return idProduto; }
    public void setIdProduto(int idProduto) { this.idProduto = idProduto; }

    public String getProduto() { return produto; }
    public void setProduto(String produto) { this.produto = produto; }

    @Override
    public String toString() {
        return String.format("[%d] veiculo %d -> produto %d: %s", id, idVeiculo, idProduto, produto);
    }
}
