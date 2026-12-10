package dao;

import model.Multa;
import util.RemoteClient;

import java.util.List;

public final class MultaDAO {
    private MultaDAO() {}

    public static List<Multa> obterTodas() {
        return RemoteClient.callList("multa.obterTodas", Multa.class);
    }

    public static boolean registrarPagamento(int multaId, String observacoes) {
        return RemoteClient.call("multa.registrarPagamento", Boolean.class, null, multaId, observacoes);
    }

    public static boolean dispensar(int multaId, String observacoes) {
        return RemoteClient.call("multa.dispensar", Boolean.class, null, multaId, observacoes);
    }
}
