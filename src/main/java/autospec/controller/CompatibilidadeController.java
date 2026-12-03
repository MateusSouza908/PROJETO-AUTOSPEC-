package autospec.controller;

import autospec.dao.CompatibilidadeDAO;
import autospec.dao.ProdutoDAO;
import autospec.model.Compatibilidade;
import autospec.model.Produto;

import java.sql.SQLException;
import java.util.List;

// Controller da tabela filha. Aqui a regra principal do sistema aparece:
// so existe recomendacao se houver um registro de compatibilidade.
public class CompatibilidadeController {

    private final CompatibilidadeDAO dao = new CompatibilidadeDAO();
    private final ProdutoDAO produtoDao = new ProdutoDAO();

    public Resultado cadastrar(int idVeiculo, int idProduto) {
        try {
            dao.inserir(new Compatibilidade(idVeiculo, idProduto));
            return Resultado.ok("Compatibilidade cadastrada com sucesso.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    public List<Compatibilidade> listarPorVeiculo(int idVeiculo) throws SQLException {
        return dao.listarPorVeiculo(idVeiculo);
    }

    public List<Produto> listarProdutos() throws SQLException {
        return produtoDao.listar();
    }

    public Resultado atualizar(int id, int novoIdProduto) {
        try {
            return dao.atualizar(id, novoIdProduto)
                    ? Resultado.ok("Compatibilidade atualizada com sucesso.")
                    : Resultado.erro("Compatibilidade nao encontrada.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    public Resultado excluir(int id) {
        try {
            return dao.excluir(id)
                    ? Resultado.ok("Compatibilidade excluida com sucesso.")
                    : Resultado.erro("Compatibilidade nao encontrada.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    private String traduzir(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062: return "Esse veiculo ja tem compatibilidade com esse produto.";
            case 1452: return "Veiculo ou produto inexistente.";
            default:   return "Erro no banco de dados: " + e.getMessage();
        }
    }
}
