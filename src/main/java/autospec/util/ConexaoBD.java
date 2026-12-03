package autospec.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Unico lugar do projeto que sabe como conectar no MySQL.
public class ConexaoBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/autospec?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String SENHA = "SUA_SENHA_AQUI"; // troque pela senha do seu MySQL

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
