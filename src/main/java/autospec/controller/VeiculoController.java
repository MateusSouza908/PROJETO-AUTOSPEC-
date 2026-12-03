package autospec.controller;

import autospec.dao.VeiculoDAO;
import autospec.model.Veiculo;

import java.sql.SQLException;
import java.util.List;

// Controller: valida os dados que vem da View e chama o DAO.
public class VeiculoController {

    private final VeiculoDAO dao = new VeiculoDAO();

    public Resultado cadastrar(String marca, String modelo, String versao, String anoTexto, String furacao) {
        String erro = validar(marca, modelo, versao, anoTexto, furacao);
        if (erro != null) {
            return Resultado.erro(erro);
        }
        try {
            dao.inserir(new Veiculo(marca.trim(), modelo.trim(), versao.trim(),
                    Integer.parseInt(anoTexto.trim()), furacao.trim()));
            return Resultado.ok("Veiculo cadastrado com sucesso.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    public List<Veiculo> listar() throws SQLException {
        return dao.listar();
    }

    // Campo em branco significa "manter o valor atual".
    public Resultado atualizar(int id, String marca, String modelo, String versao, String anoTexto, String furacao) {
        try {
            Veiculo v = dao.buscarPorId(id);
            if (v == null) {
                return Resultado.erro("Veiculo nao encontrado.");
            }
            if (!marca.isBlank()) v.setMarca(marca.trim());
            if (!modelo.isBlank()) v.setModelo(modelo.trim());
            if (!versao.isBlank()) v.setVersao(versao.trim());
            if (!anoTexto.isBlank()) {
                if (!anoValido(anoTexto)) return Resultado.erro("Ano invalido (use um numero entre 1950 e 2100).");
                v.setAno(Integer.parseInt(anoTexto.trim()));
            }
            if (!furacao.isBlank()) {
                if (!furacaoValida(furacao)) return Resultado.erro("Furacao invalida (use o formato 4x100 ou 5x114.3).");
                v.setFuracao(furacao.trim());
            }
            return dao.atualizar(v)
                    ? Resultado.ok("Veiculo atualizado com sucesso.")
                    : Resultado.erro("Nada foi atualizado.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    public Resultado excluir(int id) {
        try {
            return dao.excluir(id)
                    ? Resultado.ok("Veiculo excluido com sucesso.")
                    : Resultado.erro("Veiculo nao encontrado.");
        } catch (SQLException e) {
            return Resultado.erro(traduzir(e));
        }
    }

    private String validar(String marca, String modelo, String versao, String anoTexto, String furacao) {
        if (marca.isBlank() || modelo.isBlank() || versao.isBlank()) {
            return "Marca, modelo e versao sao obrigatorios.";
        }
        if (!anoValido(anoTexto)) {
            return "Ano invalido (use um numero entre 1950 e 2100).";
        }
        if (!furacaoValida(furacao)) {
            return "Furacao invalida (use o formato 4x100 ou 5x114.3).";
        }
        return null;
    }

    private boolean anoValido(String texto) {
        try {
            int ano = Integer.parseInt(texto.trim());
            return ano >= 1950 && ano <= 2100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean furacaoValida(String texto) {
        return texto.trim().matches("^[0-9]x[0-9]+([.][0-9])?$");
    }

    // Transforma erros do MySQL em mensagens que o usuario entende.
    private String traduzir(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062: return "Ja existe um veiculo com essa marca, modelo, versao e ano.";
            case 1451: return "Nao e possivel excluir: o veiculo tem compatibilidades ou atendimentos. Exclua-os antes.";
            default:   return "Erro no banco de dados: " + e.getMessage();
        }
    }
}
