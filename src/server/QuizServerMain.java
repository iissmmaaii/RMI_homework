package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class QuizServerMain {
    public static void main(String[] args) {
        try {
            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("QuizService", new QuizServer());
            System.out.println("Server is running!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
