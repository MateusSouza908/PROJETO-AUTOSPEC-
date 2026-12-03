package autospec.model;

// Entidade da tabela produto (rodas e pneus). Aqui so e usada para consulta.
public class Produto {

    private int id;
    private String tipo;
    private String marca;
    private String modelo;
    private int aro;
    private String medida;
    private double preco;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAro() { return aro; }
    public void setAro(int aro) { this.aro = aro; }

    public String getMedida() { return medida; }
    public void setMedida(String medida) { this.medida = medida; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s %s - %s - R$ %.2f", id, tipo, marca, modelo, medida, preco);
    }
}
