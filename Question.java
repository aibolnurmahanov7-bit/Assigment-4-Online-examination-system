import java.util.Arrays;
import java.util.Objects;

public class Question {
    private int id;
    private String text;
    private String[] options;
    private int correctOptionIndex;
    private String category;
    private int difficulty;

    public Question(int id, String text, String[] options, int correctOptionIndex, String category, int difficulty) {
        this.id = id;
        this.text = text;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
        this.category = category;
        this.difficulty = difficulty;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public String[] getOptions() { return options; }
    public int getCorrectOptionIndex() { return correctOptionIndex; }
    public String getCategory() { return category; }
    public int getDifficulty() { return difficulty; }

    public void setId(int id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setOptions(String[] options) { this.options = options; }
    public void setCorrectOptionIndex(int correctOptionIndex) { this.correctOptionIndex = correctOptionIndex; }
    public void setCategory(String category) { this.category = category; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public boolean checkAnswer(int userAnswer) {
        return userAnswer == correctOptionIndex;
    }

    public void displayQuestion() {
        System.out.println("Q" + id + ": " + text);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ") " + options[i]);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Question{id=" + id + ", text='" + text.substring(0, Math.min(20, text.length())) + "...', " +
                "category='" + category + "', difficulty=" + difficulty + "}";
    }
}