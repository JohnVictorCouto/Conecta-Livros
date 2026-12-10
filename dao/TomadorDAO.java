package dao;

import model.Tomador;
import util.RemoteClient;

import java.util.List;

public final class TomadorDAO {
    private TomadorDAO() {}

    public static List<Tomador> obterTodos() {
        return RemoteClient.callList("tomador.obterTodos", Tomador.class);
    }

    public static boolean inserir(Tomador tomador) {
        return RemoteClient.call("tomador.inserir", Boolean.class, null, tomador);
    }

    public static boolean atualizar(Tomador tomador) {
        return RemoteClient.call("tomador.atualizar", Boolean.class, null, tomador);
    }

    public static boolean bloquear(int id, boolean bloqueado) {
        return RemoteClient.call("tomador.bloquear", Boolean.class, null, id, bloqueado);
    }
}
