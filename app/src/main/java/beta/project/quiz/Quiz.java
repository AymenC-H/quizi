package beta.project.quiz;

/**
 * Represents a Quiz entity in the quiz application.
 * Stores the quiz metadata and the list of question IDs associated with it.
 */
public class Quiz {
    private int id;
    private String name;
    private int numberOfPasses;
    private int maxTime;
    private int[] questionIds;

    public Quiz(int id, String name, int numberOfPasses, int[] questionIds, int maxTime) {
        this.id = id;
        this.name = name;
        this.numberOfPasses = numberOfPasses;
        this.questionIds = questionIds;
        this.maxTime = maxTime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNumberOfPasses() {
        return numberOfPasses;
    }

    public void setNumberOfPasses(int numberOfPasses) {
        this.numberOfPasses = numberOfPasses;
    }

    public int getMaxTime() {
        return maxTime;
    }

    public void setMaxTime(int maxTime) {
        this.maxTime = maxTime;
    }

    public int[] getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(int[] questionIds) {
        this.questionIds = questionIds;
    }
}
