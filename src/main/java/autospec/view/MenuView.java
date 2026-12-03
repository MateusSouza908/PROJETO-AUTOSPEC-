package autospec.view;

import autospec.controller.CompatibilidadeController;
import autospec.controller.VeiculoController;
import autospec.model.Compatibilidade;
import autospec.model.Produto;
import autospec.model.Veiculo;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

// View: so mostra menus e le o que o usuario digita. Nao tem SQL nem regra de negocio.
public class MenuView {

    private final Scanner teclado = new Scanner(System.in);
    private final VeiculoController veiculos = new VeiculoController();
    private final CompatibilidadeController compatibilidades = new CompatibilidadeController();

    public void iniciar() {
        int opcao;
        do {
            System.out.println();
            System.out.println("========== AUTOSPEC ==========");
            System.out.println("1 - Veiculos");
            System.out.println("2 - Compatibilidades (veiculo x produto)");
            System.out.println("0 - Sair");
            opcao = lerInt("Escolha: ");
            switch (opcao) {
                case 1: menuVeiculos(); break;
                case 2: menuCompatibilidades(); break;
                case 0: System.out.println("Ate logo!"); break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    // ---------- Veiculos ----------
    private void menuVeiculos() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- VEICULOS ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Atualizar");
            System.out.println("4 - Excluir");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");
            switch (opcao) {
                case 1: cadastrarVeiculo(); break;
                case 2: listarVeiculos(); break;
                case 3: atualizarVeiculo(); break;
                case 4: excluirVeiculo(); break;
                case 0: break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private void cadastrarVeiculo() {
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        String versao = lerTexto("Versao: ");
        String ano = lerTexto("Ano de fabricacao: ");
        String furacao = lerTexto("Furacao (ex.: 4x100): ");
        System.out.println(veiculos.cadastrar(marca, modelo, versao, ano, furacao).getMensagem());
    }

    private void listarVeiculos() {
        try {
            List<Veiculo> lista = veiculos.listar();
            if (lista.isEmpty()) {
                System.out.println("Nenhum veiculo cadastrado.");
            }
            for (Veiculo v : lista) {
                System.out.println(v);
            }
        } catch (SQLException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void atualizarVeiculo() {
        listarVeiculos();
        int id = lerInt("Id do veiculo a atualizar: ");
        System.out.println("(deixe em branco para manter o valor atual)");
        String marca = lerTexto("Nova marca: ");
        String modelo = lerTexto("Novo modelo: ");
        String versao = lerTexto("Nova versao: ");
        String ano = lerTexto("Novo ano: ");
        String furacao = lerTexto("Nova furacao: ");
        System.out.println(veiculos.atualizar(id, marca, modelo, versao, ano, furacao).getMensagem());
    }

    private void excluirVeiculo() {
        listarVeiculos();
        int id = lerInt("Id do veiculo a excluir: ");
        System.out.println(veiculos.excluir(id).getMensagem());
    }

    // ---------- Compatibilidades ----------
    private void menuCompatibilidades() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- COMPATIBILIDADES ---");
            System.out.println("1 - Cadastrar (ligar produto a um veiculo)");
            System.out.println("2 - Listar por veiculo");
            System.out.println("3 - Atualizar (trocar o produto)");
            System.out.println("4 - Excluir");
            System.out.println("5 - Ver produtos disponiveis");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");
            switch (opcao) {
                case 1: cadastrarCompatibilidade(); break;
                case 2: listarCompatibilidades(); break;
                case 3: atualizarCompatibilidade(); break;
                case 4: excluirCompatibilidade(); break;
                case 5: listarProdutos(); break;
                case 0: break;
                default: System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private void cadastrarCompatibilidade() {
        listarVeiculos();
        int idVeiculo = lerInt("Id do veiculo: ");
        listarProdutos();
        int idProduto = lerInt("Id do produto: ");
        System.out.println(compatibilidades.cadastrar(idVeiculo, idProduto).getMensagem());
    }

    private void listarCompatibilidades() {
        listarVeiculos();
        int idVeiculo = lerInt("Id do veiculo: ");
        mostrarCompatibilidades(idVeiculo);
    }

    private void mostrarCompatibilidades(int idVeiculo) {
        try {
            List<Compatibilidade> lista = compatibilidades.listarPorVeiculo(idVeiculo);
            if (lista.isEmpty()) {
                System.out.println("Esse veiculo nao tem nenhum produto compativel cadastrado.");
            }
            for (Compatibilidade c : lista) {
                System.out.println(c);
            }
        } catch (SQLException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void atualizarCompatibilidade() {
        listarVeiculos();
        int idVeiculo = lerInt("Id do veiculo: ");
        mostrarCompatibilidades(idVeiculo);
        int id = lerInt("Id da compatibilidade a atualizar: ");
        listarProdutos();
        int novoProduto = lerInt("Id do novo produto: ");
        System.out.println(compatibilidades.atualizar(id, novoProduto).getMensagem());
    }

    private void excluirCompatibilidade() {
        listarVeiculos();
        int idVeiculo = lerInt("Id do veiculo: ");
        mostrarCompatibilidades(idVeiculo);
        int id = lerInt("Id da compatibilidade a excluir: ");
        System.out.println(compatibilidades.excluir(id).getMensagem());
    }

    private void listarProdutos() {
        try {
            for (Produto p : compatibilidades.listarProdutos()) {
                System.out.println(p);
            }
        } catch (SQLException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    // ---------- Leitura do teclado ----------
    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return teclado.nextLine();
    }

    private int lerInt(String mensagem) {
        System.out.print(mensagem);
        try {
            return Integer.parseInt(teclado.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
