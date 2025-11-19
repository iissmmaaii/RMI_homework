package server;

import shared.*;

import java.io.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.*;

public class QuizServer extends UnicastRemoteObject implements QuizService {

    private final List<Question> questions = new ArrayList<>();
    private final Map<String, Integer> scores = new ConcurrentHashMap<>();
    private final Map<String, ClientCallback> callbacks = new ConcurrentHashMap<>();

    private final Random random = new Random();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private final String SCORE_FILE = "scores.dat";

    protected QuizServer() throws RemoteException {
        super();
        loadQuestions();
        loadScores();

        // إرسال الترتيب كل 5 ثوانٍ
        scheduler.scheduleAtFixedRate(() -> {
            try {
                sendLeaderboardUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 5, TimeUnit.SECONDS);

        // حفظ النتائج عند إغلاق الخادم
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Saving scores...");
            saveScores();
        }));
    }

    private void loadQuestions() {
        questions.add(new Question(1, "2 + 2 =", "4"));
        questions.add(new Question(2, "Capital of Egypt?", "Cairo"));
        questions.add(new Question(3, "Capital of France?", "Paris"));
    }

    @Override
    public synchronized Question getRandomQuestion(String studentName) {
        scores.putIfAbsent(studentName, 0);
        Question q = questions.get(random.nextInt(questions.size()));
        return new Question(q.getId(), q.getText(), null);
    }

    @Override
    public synchronized String submitAnswer(String student, int questionId, String answer) {
        scores.putIfAbsent(student, 0);

        Question found = null;
        for (Question q : questions) {
            if (q.getId() == questionId) {
                found = q;
                break;
            }
        }

        if (found == null) return "Question not found.";

        boolean correct = found.getCorrectAnswer().equalsIgnoreCase(answer.trim());

        if (correct) {
            scores.put(student, scores.get(student) + 1);
        }

        return correct
                ? "Correct! Your score: " + scores.get(student)
                : "Wrong! Your score: " + scores.get(student);
    }

    @Override
    public void registerCallback(ClientCallback callback, String studentName) {
        callbacks.put(studentName, callback);
    }

    @Override
    public void unregisterCallback(ClientCallback callback, String studentName) {
        callbacks.remove(studentName);
    }

    private String buildLeaderboard() {
        StringBuilder sb = new StringBuilder("=== Top 3 Leaderboard ===\n");

        scores.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(3)
                .forEach(entry -> sb.append(entry.getKey())
                        .append(" : ")
                        .append(entry.getValue())
                        .append("\n"));

        return sb.toString();
    }

    private void sendLeaderboardUpdate() {
        if (callbacks.isEmpty()) return;

        String leaderboard = buildLeaderboard();

        callbacks.values().forEach(cb -> {
            try {
                cb.updateLeaderboard(leaderboard);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void saveScores() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORE_FILE))) {
            oos.writeObject(scores);
            System.out.println("Scores saved successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadScores() {
        File f = new File(SCORE_FILE);
        if (!f.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SCORE_FILE))) {
            Map<String, Integer> loaded = (Map<String, Integer>) ois.readObject();
            scores.putAll(loaded);
            System.out.println("Scores loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
