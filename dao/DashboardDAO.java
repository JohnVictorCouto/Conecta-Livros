package dao;

import model.DashboardResumo;
import util.RemoteClient;

public final class DashboardDAO {
    private DashboardDAO() {}

    public static DashboardResumo obterResumo() {
        return RemoteClient.call("dashboard.obterResumo", DashboardResumo.class, null);
    }
}
