package client;

import shared.*;

import java.rmi.Naming;
import java.util.Scanner;

public class QuizClient {
    public static void main(String[] args) {
        try {
            QuizService service = (QuizService) Naming.lookup("rmi://localhost/QuizService");
            Scanner sc = new Scanner(System.in);

            System.out.print("Enter your name: ");
            String name = sc.nextLine();

            ClientCallbackImpl cb = new ClientCallbackImpl();
            service.registerCallback(cb, name);

            while (true) {
                System.out.println("1) New Question");
                System.out.println("2) Submit Answer");
                System.out.println("3) Exit");
                System.out.print("> ");

                int ch = Integer.parseInt(sc.nextLine());

                if (ch == 1) {
                    Question q = service.getRandomQuestion(name);
                    System.out.println("Question #" + q.getId() + ": " + q.getText());
                } else if (ch == 2) {
                    System.out.print("Enter Question ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter your answer: ");
                    String ans = sc.nextLine();
                    System.out.println(service.submitAnswer(name, id, ans));
                } else break;
            }

            service.unregisterCallback(cb, name);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
