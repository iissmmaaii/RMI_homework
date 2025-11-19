package shared;

import java.io.Serializable;

public class Question implements Serializable {
    private int id;
    private String text;
    private String correctAnswer;

    public Question(int id, String text, String correctAnswer) {
        this.id = id;
        this.text = text;
        this.correctAnswer = correctAnswer;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public String getCorrectAnswer() { return correctAnswer; }
}
