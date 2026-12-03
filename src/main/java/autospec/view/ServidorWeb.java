package autospec.view;

import autospec.controller.CompatibilidadeController;
import autospec.controller.Resultado;
import autospec.controller.VeiculoController;
import autospec.model.Compatibilidade;
import autospec.model.Produto;
import autospec.model.Veiculo;
import autospec.util.Json;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// View web: sobe um servidor local, entrega a pagina (web/index.html) e recebe os
// pedidos da pagina. Nao tem SQL nem regra de negocio: repassa tudo aos Controllers.
public class ServidorWeb {

    private final VeiculoController veiculos = new VeiculoController();
    private final CompatibilidadeController compatibilidades = new CompatibilidadeController();

    public void iniciar(int porta) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/api/veiculos", this::veiculosApi);
        servidor.createContext("/api/produtos", this::produtosApi);
        servidor.createContext("/api/compatibilidades", this::compatibilidadesApi);
        servidor.createContext("/", this::paginaInicial);
        servidor.start();
        System.out.println("AUTOSPEC no ar: abra http://localhost:" + porta + " no navegador");
    }

    // ---------- /api/veiculos ----------
    private void veiculosApi(HttpExchange ex) throws IOException {
        try {
            int id = idDoCaminho(ex);
            switch (ex.getRequestMethod()) {
                case "GET":
                    responder(ex, 200, listaDeVeiculos(veiculos.listar()));
                    break;
                case "POST": {
                    Map<String, String> d = lerCorpo(ex);
                    responderResultado(ex, veiculos.cadastrar(campo(d, "marca"), campo(d, "modelo"),
                            campo(d, "versao"), campo(d, "ano"), campo(d, "furacao")));
                    break;
                }
                case "PUT": {
                    Map<String, String> d = lerCorpo(ex);
                    responderResultado(ex, veiculos.atualizar(id, campo(d, "marca"), campo(d, "modelo"),
                            campo(d, "versao"), campo(d, "ano"), campo(d, "furacao")));
                    break;
                }
                case "DELETE":
                    responderResultado(ex, veiculos.excluir(id));
                    break;
                default:
                    responder(ex, 405, mensagem(false, "Metodo nao permitido."));
            }
        } catch (SQLException e) {
            responder(ex, 500, mensagem(false, "Erro no banco de dados: " + e.getMessage()));
        } catch (Exception e) {
            responder(ex, 500, mensagem(false, "Erro inesperado: " + e.getMessage()));
        }
    }

    // ---------- /api/produtos ----------
    private void produtosApi(HttpExchange ex) throws IOException {
        try {
            List<String> itens = new ArrayList<>();
            for (Produto p : compatibilidades.listarProdutos()) {
                itens.add("{\"id\":" + p.getId() + ",\"tipo\":" + Json.texto(p.getTipo())
                        + ",\"marca\":" + Json.texto(p.getMarca()) + ",\"modelo\":" + Json.texto(p.getModelo())
                        + ",\"aro\":" + p.getAro() + ",\"medida\":" + Json.texto(p.getMedida())
                        + ",\"preco\":" + String.format(Locale.US, "%.2f", p.getPreco()) + "}");
            }
            responder(ex, 200, "[" + String.join(",", itens) + "]");
        } catch (SQLException e) {
            responder(ex, 500, mensagem(false, "Erro no banco de dados: " + e.getMessage()));
        } catch (Exception e) {
            responder(ex, 500, mensagem(false, "Erro inesperado: " + e.getMessage()));
        }
    }

    // ---------- /api/compatibilidades ----------
    private void compatibilidadesApi(HttpExchange ex) throws IOException {
        try {
            int id = idDoCaminho(ex);
            switch (ex.getRequestMethod()) {
                case "GET": {
                    int idVeiculo = numero(parametro(ex, "veiculo"));
                    List<String> itens = new ArrayList<>();
                    for (Compatibilidade c : compatibilidades.listarPorVeiculo(idVeiculo)) {
                        itens.add("{\"id\":" + c.getId() + ",\"idVeiculo\":" + c.getIdVeiculo()
                                + ",\"idProduto\":" + c.getIdProduto() + ",\"produto\":" + Json.texto(c.getProduto()) + "}");
                    }
                    responder(ex, 200, "[" + String.join(",", itens) + "]");
                    break;
                }
                case "POST": {
                    Map<String, String> d = lerCorpo(ex);
                    responderResultado(ex, compatibilidades.cadastrar(numero(campo(d, "idVeiculo")), numero(campo(d, "idProduto"))));
                    break;
                }
                case "PUT": {
                    Map<String, String> d = lerCorpo(ex);
                    responderResultado(ex, compatibilidades.atualizar(id, numero(campo(d, "idProduto"))));
                    break;
                }
                case "DELETE":
                    responderResultado(ex, compatibilidades.excluir(id));
                    break;
                default:
                    responder(ex, 405, mensagem(false, "Metodo nao permitido."));
            }
        } catch (SQLException e) {
            responder(ex, 500, mensagem(false, "Erro no banco de dados: " + e.getMessage()));
        } catch (Exception e) {
            responder(ex, 500, mensagem(false, "Erro inesperado: " + e.getMessage()));
        }
    }

    // ---------- pagina ----------
    private void paginaInicial(HttpExchange ex) throws IOException {
        String caminho = ex.getRequestURI().getPath();
        if (!caminho.equals("/") && !caminho.equals("/index.html")) {
            responder(ex, 404, mensagem(false, "Pagina nao encontrada."));
            return;
        }
        try (InputStream in = getClass().getResourceAsStream("/web/index.html")) {
            if (in == null) {
                responder(ex, 404, mensagem(false, "Arquivo web/index.html nao encontrado."));
                return;
            }
            enviar(ex, 200, "text/html; charset=utf-8", in.readAllBytes());
        }
    }

    // ---------- apoio ----------
    private String listaDeVeiculos(List<Veiculo> lista) {
        List<String> itens = new ArrayList<>();
        for (Veiculo v : lista) {
            itens.add("{\"id\":" + v.getId() + ",\"marca\":" + Json.texto(v.getMarca())
                    + ",\"modelo\":" + Json.texto(v.getModelo()) + ",\"versao\":" + Json.texto(v.getVersao())
                    + ",\"ano\":" + v.getAno() + ",\"furacao\":" + Json.texto(v.getFuracao()) + "}");
        }
        return "[" + String.join(",", itens) + "]";
    }

    private void responderResultado(HttpExchange ex, Resultado r) throws IOException {
        responder(ex, r.isSucesso() ? 200 : 400, mensagem(r.isSucesso(), r.getMensagem()));
    }

    private String mensagem(boolean sucesso, String texto) {
        return "{\"sucesso\":" + sucesso + ",\"mensagem\":" + Json.texto(texto) + "}";
    }

    private void responder(HttpExchange ex, int status, String json) throws IOException {
        enviar(ex, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private void enviar(HttpExchange ex, int status, String tipo, byte[] corpo) throws IOException {
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.sendResponseHeaders(status, corpo.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(corpo);
        }
    }

    private Map<String, String> lerCorpo(HttpExchange ex) throws IOException {
        return Json.lerObjeto(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    private String campo(Map<String, String> dados, String nome) {
        return dados.getOrDefault(nome, "");
    }

    // /api/veiculos/12 -> 12
    private int idDoCaminho(HttpExchange ex) {
        String[] partes = ex.getRequestURI().getPath().split("/");
        return partes.length >= 4 ? numero(partes[3]) : -1;
    }

    private String parametro(HttpExchange ex, String nome) {
        String consulta = ex.getRequestURI().getQuery();
        if (consulta != null) {
            for (String par : consulta.split("&")) {
                String[] kv = par.split("=");
                if (kv.length == 2 && kv[0].equals(nome)) {
                    return kv[1];
                }
            }
        }
        return "";
    }

    private int numero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
