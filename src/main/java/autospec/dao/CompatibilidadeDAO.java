package autospec.dao;

import autospec.model.Compatibilidade;
import autospec.util.ConexaoBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO: concentra todo o SQL da tabela compatibilidade.
public class CompatibilidadeDAO {

    public void inserir(Compatibilidade c) throws SQLException {
        String sql = "insert into compatibilidade (id_veiculo, id_produto) values (?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getIdVeiculo());
            ps.setInt(2, c.getIdProduto());
            ps.executeUpdate();
        }
    }

    // Lista as compatibilidades de um veiculo, trazendo a descricao do produto com JOIN.
    public List<Compatibilidade> listarPorVeiculo(int idVeiculo) throws SQLException {
        String sql = "select c.id_compatibilidade, c.id_veiculo, c.id_produto, "
                + "concat(p.tipo, ' ', p.marca, ' ', p.modelo, ' - ', p.medida) as produto "
                + "from compatibilidade c "
                + "join produto p on p.id_produto = c.id_produto "
                + "where c.id_veiculo = ? order by c.id_compatibilidade";
        List<Compatibilidade> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeiculo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compatibilidade c = new Compatibilidade();
                    c.setId(rs.getInt("id_compatibilidade"));
                    c.setIdVeiculo(rs.getInt("id_veiculo"));
                    c.setIdProduto(rs.getInt("id_produto"));
                    c.setProduto(rs.getString("produto"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public boolean atualizar(int id, int novoIdProduto) throws SQLException {
        String sql = "update compatibilidade set id_produto = ? where id_compatibilidade = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, novoIdProduto);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "delete from compatibilidade where id_compatibilidade = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
