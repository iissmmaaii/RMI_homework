package shared;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientCallback extends Remote {
    void updateLeaderboard(String leaderboard) throws RemoteException;
}
