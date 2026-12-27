package dao;

import model.Reserva;
import util.RemoteClient;

import java.time.LocalDateTime;
import java.util.List;

public final class ReservaDAO {
    private ReservaDAO() {}

    public static List<Reserva> obterTodas() {
        return RemoteClient.callList("reserva.obterTodas", Reserva.class);
    }

    public static boolean criar(int tomadorId, int livroId) {
        return RemoteClient.call("reserva.criar", Boolean.class, null, tomadorId, livroId);
    }

    public static boolean cancelar(int reservaId) {
        return RemoteClient.call("reserva.cancelar", Boolean.class, null, reservaId);
    }

    public static boolean confirmarRetirada(int reservaId, LocalDateTime vencimento) {
        return RemoteClient.call("reserva.confirmarRetirada", Boolean.class, null, reservaId, vencimento);
    }
}
