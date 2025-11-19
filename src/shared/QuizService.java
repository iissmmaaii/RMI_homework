package shared;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface QuizService extends Remote {
    Question getRandomQuestion(String studentName) throws RemoteException;
    String submitAnswer(String studentName, int questionId, String answer) throws RemoteException;
    void registerCallback(ClientCallback callback, String studentName) throws RemoteException;
    void unregisterCallback(ClientCallback callback, String studentName) throws RemoteException;
}
