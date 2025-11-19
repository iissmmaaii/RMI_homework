package client;

import shared.ClientCallback;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientCallbackImpl extends UnicastRemoteObject implements ClientCallback {

    protected ClientCallbackImpl() throws RemoteException { super(); }

    @Override
    public void updateLeaderboard(String leaderboard) throws RemoteException {
        System.out.println("Leaderboard Update:\n" + leaderboard);
    }
}
