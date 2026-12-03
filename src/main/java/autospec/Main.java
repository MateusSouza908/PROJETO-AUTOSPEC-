package autospec;

import autospec.view.MenuView;
import autospec.view.ServidorWeb;

public class Main {

    // Sem argumentos: sobe a interface web (http://localhost:8080).
    // Com o argumento "console": abre o menu em modo texto.
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("console")) {
            new MenuView().iniciar();
        } else {
            new ServidorWeb().iniciar(8080);
        }
    }
}
