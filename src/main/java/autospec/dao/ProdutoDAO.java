package autospec.dao;

import autospec.model.Produto;
import autospec.util.ConexaoBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO de leitura da tabela produto, usado para escolher o produto de uma compatibilidade.
public class ProdutoDAO {

    public List<Produto> listar() throws SQLException {
        String sql = "select id_produto, tipo, marca, modelo, aro, medida, preco from produto order by id_produto";
        List<Produto> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto p = new Produto();
                p.setId(rs.getInt("id_produto"));
                p.setTipo(rs.getString("tipo"));
                p.setMarca(rs.getString("marca"));
                p.setModelo(rs.getString("modelo"));
                p.setAro(rs.getInt("aro"));
                p.setMedida(rs.getString("medida"));
                p.setPreco(rs.getDouble("preco"));
                lista.add(p);
            }
        }
        return lista;
    }
}
