package beta.project.quiz;

/**
 * Represents a Score entity in the quiz application.
 * Stores the child's name, the number of quizzes passed, and the average score.
 */
public class Score {
    private String childName;
    private int numberOfPasses;
    private double averageValue;

    public Score(String childName, int numberOfPasses, double averageValue) {
        this.childName = childName;
        this.numberOfPasses = numberOfPasses;
        this.averageValue = averageValue;
    }

    public String getChildName() {
        return childName;
    }

    public void setChildName(String childName) {
        this.childName = childName;
    }

    public int getNumberOfPasses() {
        return numberOfPasses;
    }

    public void setNumberOfPasses(int numberOfPasses) {
        this.numberOfPasses = numberOfPasses;
    }

    public double getAverageValue() {
        return averageValue;
    }

    public void setAverageValue(double averageValue) {
        this.averageValue = averageValue;
    }
}
