package autospec.dao;

import autospec.model.Veiculo;
import autospec.util.ConexaoBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// DAO: concentra todo o SQL da tabela veiculo.
public class VeiculoDAO {

    public void inserir(Veiculo v) throws SQLException {
        String sql = "insert into veiculo (marca, modelo, versao, ano, furacao) values (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setString(3, v.getVersao());
            ps.setInt(4, v.getAno());
            ps.setString(5, v.getFuracao());
            ps.executeUpdate();
        }
    }

    public List<Veiculo> listar() throws SQLException {
        String sql = "select id_veiculo, marca, modelo, versao, ano, furacao from veiculo order by id_veiculo";
        List<Veiculo> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(montar(rs));
            }
        }
        return lista;
    }

    public Veiculo buscarPorId(int id) throws SQLException {
        String sql = "select id_veiculo, marca, modelo, versao, ano, furacao from veiculo where id_veiculo = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    public boolean atualizar(Veiculo v) throws SQLException {
        String sql = "update veiculo set marca = ?, modelo = ?, versao = ?, ano = ?, furacao = ? where id_veiculo = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setString(3, v.getVersao());
            ps.setInt(4, v.getAno());
            ps.setString(5, v.getFuracao());
            ps.setInt(6, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "delete from veiculo where id_veiculo = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Veiculo montar(ResultSet rs) throws SQLException {
        Veiculo v = new Veiculo();
        v.setId(rs.getInt("id_veiculo"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setVersao(rs.getString("versao"));
        v.setAno(rs.getInt("ano"));
        v.setFuracao(rs.getString("furacao"));
        return v;
    }
}
