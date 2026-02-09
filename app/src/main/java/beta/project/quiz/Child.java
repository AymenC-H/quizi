package beta.project.quiz;

/**
 * Represents a Child entity in the quiz application.
 * Stores the child's name and the date they were added.
 */
public class Child {
    private String name;
    private long dateAdded;

    public Child(String name, long dateAdded) {
        this.name = name;
        this.dateAdded = dateAdded;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(long dateAdded) {
        this.dateAdded = dateAdded;
    }
}
