# AUTOSPEC - Recomendacao de rodas e pneus compativeis

Sistema em Java com interface web que cadastra veiculos e registra quais rodas e pneus sao compativeis com cada um. A ideia da startup AUTOSPEC e evitar que uma loja venda um produto que nao serve no carro do cliente: so e recomendado o que tem um registro de compatibilidade no banco.

Tudo o que e feito na interface web e gravado no MySQL.

## Integrantes

- Mateus de Souza Amaral - RA: _preencher_

## Funcionalidades (CRUD completo nas duas tabelas)

| Tabela | Cadastrar | Listar | Atualizar | Excluir |
|---|---|---|---|---|
| `veiculo` (pai) | sim | sim | sim (editar) | sim |
| `compatibilidade` (filha, liga veiculo e produto) | sim (vincular produto) | sim (por veiculo, com JOIN) | sim (trocar o produto) | sim |

Relacionamento: um veiculo tem varias compatibilidades (1 para N). A tabela `compatibilidade` tambem referencia a tabela `produto`, que e somente consultada para escolher o produto.

Validacoes e regras: marca, modelo e versao obrigatorios, ano entre 1950 e 2100, furacao no formato `4x100`, veiculo repetido bloqueado e veiculo com compatibilidades nao pode ser excluido (integridade referencial).

## Arquitetura (MVC + DAO)

```
src/main/java/autospec/
├── Main.java
├── model/        Veiculo, Compatibilidade, Produto (entidades)
├── dao/          VeiculoDAO, CompatibilidadeDAO, ProdutoDAO (todo o SQL com JDBC)
├── controller/   VeiculoController, CompatibilidadeController, Resultado (validacao e regras)
├── view/         ServidorWeb (interface web) e MenuView (menu em console)
└── util/         ConexaoBD (conexao com o MySQL) e Json (apoio)
src/main/resources/web/index.html   (pagina da interface)
```

- **Model:** classes que representam as tabelas.
- **DAO:** unico lugar com comandos SQL; usa `PreparedStatement`.
- **Controller:** valida os dados vindos da View, chama o DAO e devolve um `Resultado` (sucesso e mensagem).
- **View:** a pagina `index.html` (HTML, CSS e JavaScript) e o `ServidorWeb`, que recebe os pedidos da pagina e repassa aos Controllers. Nao tem SQL nem regras de negocio. O `MenuView` e uma View alternativa em console.

## Tecnologias

- Java 17 ou superior (servidor HTTP embutido do proprio JDK, `com.sun.net.httpserver`)
- Maven
- MySQL 8.0 ou superior
- Driver JDBC `mysql-connector-j` 8.3.0
- HTML, CSS e JavaScript na interface web
- IDE sugerida: IntelliJ IDEA

## Como instalar e executar

1. Instale o JDK 17+ e o MySQL 8.
2. Abra o MySQL Workbench e execute o arquivo `banco/autospec.sql` inteiro. Ele recria o banco `autospec`, as tabelas e os dados de exemplo.
3. Abra `src/main/java/autospec/util/ConexaoBD.java` e troque `SUA_SENHA_AQUI` pela senha do seu MySQL (usuario `root`, porta 3306).
4. Abra a pasta do projeto no IntelliJ (File > Open, escolhendo o `pom.xml`). Aguarde o Maven baixar o driver.
5. Execute a classe `autospec.Main`. O console mostra `AUTOSPEC no ar`.
6. Abra `http://localhost:8080` no navegador.

Para usar o menu em modo texto, rode `autospec.Main` com o argumento `console`.

## Screenshots

### Aba Veiculos (cadastro, listagem, edicao e exclusao)
![Aba Veiculos](imagens/veiculos.png)

### Aba Compatibilidades (vincular, trocar e excluir produtos)
![Aba Compatibilidades](imagens/compatibilidades.png)

### Dados gravados no MySQL Workbench
![MySQL Workbench](imagens/mysql.png)

## Transparencia de IA

_Ajuste este texto para refletir exatamente o que o grupo fez._

Foi usada a IA Claude (Anthropic) como apoio neste projeto:

- Geracao da estrutura inicial do projeto em pacotes MVC e das classes Model, DAO, Controller e View.
- Escrita da interface web, do servidor HTTP, do script de banco de dados e do README.
- Explicacao do funcionamento do codigo e do roteiro do video.

O grupo revisou o codigo, configurou o ambiente, executou e testou todas as operacoes de CRUD pela interface e no MySQL e gravou o video de demonstracao.
