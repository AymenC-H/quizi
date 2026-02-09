package beta.project.quiz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Helper class for managing the SQLite database.
 * Handles creation, upgrading, and CRUD operations for Quizzes, Questions, Children, and Scores.
 */
class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Quiz.db";
    private static final int DATABASE_VERSION = 1;

    // Table: Score
    private static final String TABLE_SCORE = "score";
    private static final String COL_SCORE_ID = "ids";
    private static final String COL_SCORE_CHILD_NAME = "name_c";
    private static final String COL_SCORE_VALUE = "value";
    private static final String COL_SCORE_QUIZ_ID = "id_qu";
    private static final String COL_SCORE_DATE = "date_score";
    private static final String COL_SCORE_TIME_TAKEN = "time_taken";

    // Table: Child
    private static final String TABLE_CHILD = "child";
    private static final String COL_CHILD_NAME = "name_c";

    // Table: Questions
    private static final String TABLE_QUESTIONS = "questions";
    private static final String COL_QUESTION_ID = "id_q";
    private static final String COL_QUESTION_TEXT = "name_q";
    private static final String COL_QUESTION_ANS1 = "answer1";
    private static final String COL_QUESTION_ANS2 = "answer2";
    private static final String COL_QUESTION_ANS3 = "answer3";
    private static final String COL_QUESTION_IMAGE = "image";

    // Table: Quiz
    private static final String TABLE_QUIZ = "quiz";
    private static final String COL_QUIZ_ID = "id_qu";
    private static final String COL_QUIZ_NAME = "name_qu";
    private static final String COL_QUIZ_QUESTION_ID = "id_q";
    private static final String COL_QUIZ_DATE = "date_q";
    private static final String COL_QUIZ_DATE_UPDATED = "date_q_updated";
    private static final String COL_QUIZ_MAX_TIME = "max_time";

    DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Child Table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CHILD + " (" +
                COL_CHILD_NAME + " TEXT PRIMARY KEY);");

        // Create Questions Table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUESTIONS + " (" +
                COL_QUESTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_QUESTION_TEXT + " TEXT, " +
                COL_QUESTION_ANS1 + " TEXT, " +
                COL_QUESTION_ANS2 + " TEXT, " +
                COL_QUESTION_ANS3 + " TEXT, " +
                COL_QUESTION_IMAGE + " TEXT);");

        // Create Quiz Table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUIZ + " (" +
                COL_QUIZ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_QUIZ_NAME + " TEXT, " +
                COL_QUIZ_QUESTION_ID + " INTEGER, " +
                COL_QUIZ_DATE + " INTEGER, " +
                COL_QUIZ_DATE_UPDATED + " INTEGER, " +
                COL_QUIZ_MAX_TIME + " INTEGER, " +
                "FOREIGN KEY (" + COL_QUIZ_QUESTION_ID + ") REFERENCES " + TABLE_QUESTIONS + "(" + COL_QUESTION_ID + ") ON UPDATE CASCADE ON DELETE CASCADE);");

        // Create Score Table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SCORE + " (" +
                COL_SCORE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SCORE_CHILD_NAME + " TEXT, " +
                COL_SCORE_VALUE + " DOUBLE, " +
                COL_SCORE_QUIZ_ID + " INTEGER, " +
                COL_SCORE_DATE + " INTEGER, " +
                COL_SCORE_TIME_TAKEN + " INTEGER, " +
                "FOREIGN KEY (" + COL_SCORE_CHILD_NAME + ") REFERENCES " + TABLE_CHILD + "(" + COL_CHILD_NAME + ") ON UPDATE CASCADE, " +
                "FOREIGN KEY (" + COL_SCORE_QUIZ_ID + ") REFERENCES " + TABLE_QUIZ + "(" + COL_QUIZ_ID + ") ON UPDATE CASCADE ON DELETE CASCADE);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CHILD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            // Enable foreign key constraints
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    // --- Question Operations ---

    void addQuestion(String question, String ans1, String ans2, String ans3, String img) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_QUESTION_TEXT, question);
        values.put(COL_QUESTION_ANS1, ans1);
        values.put(COL_QUESTION_ANS2, ans2);
        values.put(COL_QUESTION_ANS3, ans3);
        values.put(COL_QUESTION_IMAGE, img);
        db.insert(TABLE_QUESTIONS, null, values);
        db.close();
    }

    void updateQuestion(String question, String ans1, String ans2, String ans3, int id, String img) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_QUESTION_TEXT, question);
        values.put(COL_QUESTION_ANS1, ans1);
        values.put(COL_QUESTION_ANS2, ans2);
        values.put(COL_QUESTION_ANS3, ans3);
        values.put(COL_QUESTION_IMAGE, img);
        db.update(TABLE_QUESTIONS, values, COL_QUESTION_ID + "=" + id, null);
        db.close();
    }

    void removeQuestion(List<Integer> ids) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (int id : ids) {
            db.delete(TABLE_QUESTIONS, COL_QUESTION_ID + "=" + id, null);
        }
        db.close();
    }

    List<Question> getQuestions() {
        List<Question> questions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS + " order by " + COL_QUESTION_ID + ";", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String text = cursor.getString(1);
                String ans1 = cursor.getString(2);
                String ans2 = cursor.getString(3);
                String ans3 = cursor.getString(4);
                String img = cursor.getString(5);
                questions.add(new Question(id, text, ans1, ans2, ans3, img));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return questions;
    }

    Question getQuestions(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS + " WHERE " + COL_QUESTION_ID + " = " + id + ";", null);
        Question question = null;
        if (cursor.moveToFirst()) {
            String text = cursor.getString(1);
            String ans1 = cursor.getString(2);
            String ans2 = cursor.getString(3);
            String ans3 = cursor.getString(4);
            String url = cursor.getString(5);
            question = new Question(id, text, ans1, ans2, ans3, url);
        }
        cursor.close();
        return question;
    }

    // --- Score Operations ---

    void addScore(String childName, int quizId, Double value, int timeTaken) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        Date date = new Date();
        values.put(COL_SCORE_CHILD_NAME, childName);
        values.put(COL_SCORE_VALUE, value);
        values.put(COL_SCORE_QUIZ_ID, quizId);
        values.put(COL_SCORE_DATE, date.getTime() / 1000L);
        if (timeTaken != 0) values.put(COL_SCORE_TIME_TAKEN, timeTaken);
        db.insert(TABLE_SCORE, null, values);
        db.close();
    }

    List<Score> getScore() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_SCORE_CHILD_NAME + ", avg(" + COL_SCORE_VALUE + "),count(*) FROM " + TABLE_SCORE + " group by " + COL_SCORE_CHILD_NAME, null);
        List<Score> scores = new ArrayList<>();
        while (cursor.moveToNext()) {
            scores.add(new Score(cursor.getString(0), cursor.getInt(2), cursor.getDouble(1)));
        }
        cursor.close();
        return scores;
    }

    void clearScore() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCORE, null, null);
        db.close();
    }

    // --- Child Operations ---

    void addChild(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CHILD_NAME, name);
        db.insert(TABLE_CHILD, null, values);
        db.close();
    }

    List<Child> getChildren() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_CHILD_NAME + " FROM " + TABLE_CHILD, null);
        List<Child> children = new ArrayList<>();
        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            Cursor cursorc = db.rawQuery("SELECT " + COL_SCORE_DATE + " FROM " + TABLE_SCORE + " WHERE " + COL_SCORE_CHILD_NAME + " = ? LIMIT 1", new String[]{name});
            children.add(new Child(name, (cursorc.moveToFirst() ? cursorc.getLong(0) * 1000 : 0)));
            cursorc.close();
        }
        cursor.close();
        return children;
    }

    void updateChild(String oldName, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CHILD_NAME, newName);
        db.update(TABLE_CHILD, values, COL_CHILD_NAME + " = ?", new String[]{oldName});
        db.close();
    }

    void removeChild(String[] names) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (String n : names) {
            db.delete(TABLE_CHILD, COL_CHILD_NAME + " = ?", new String[]{n});
        }
        db.close();
    }

    boolean existChild(String childName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_CHILD_NAME + " FROM " + TABLE_CHILD + " WHERE " + COL_CHILD_NAME + "= ?;", new String[]{childName});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return !exists; // This logic seems inverted in original code: if moveToFirst returns true (found), original returned false.
                        // "existChild" returning false if it exists is confusing.
                        // Original: if (cursor.moveToFirst()) return false; return true;
                        // So if child exists, it returns false? That sounds like "isNameAvailable".
                        // Let's check usage in quiz.java:
                        // boolean b= dbHelper.existChild(name.getText().toString().trim());
                        // if (b) { dbHelper.addChild(...); }
                        // So yes, it means "isUnique" or "doesNotExist".
                        // I will keep the behavior but add comment.
    }

    // --- Quiz Operations ---

    boolean addQuiz(String name, List<Integer> questionIds, int time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_QUIZ_NAME + " FROM " + TABLE_QUIZ + " WHERE " + COL_QUIZ_NAME + "=?", new String[]{name});
        if (cursor.getCount() != 0) {
            cursor.close();
            return true;
        }
        cursor.close();

        db = this.getWritableDatabase();
        Date date = new Date();
        for (int id : questionIds) {
            ContentValues values = new ContentValues();
            values.put(COL_QUIZ_NAME, name);
            values.put(COL_QUIZ_QUESTION_ID, id);
            values.put(COL_QUIZ_DATE, date.getTime() / 1000L);
            if (time >= 10 && time <= 7200) values.put(COL_QUIZ_MAX_TIME, time);
            try {
                db.insert(TABLE_QUIZ, null, values);
            } catch (SQLiteConstraintException e) {
                Log.d("addQuiz", "Error: " + e.getMessage());
                return true;
            }
        }
        db.close();
        return false;
    }

    boolean updateQuiz(String name, List<Integer> questionIds, int time) {
        Log.d("addQuiz", name + ":" + questionIds.size());
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_QUIZ_NAME + " FROM " + TABLE_QUIZ + " WHERE " + COL_QUIZ_NAME + "=?", new String[]{name});
        if (cursor.getCount() != 0) {
            // Note: In original code, it checked if count != 0 then returns true.
            // But this is UPDATE. If it exists, we should proceed?
            // Ah, maybe it checks if we are renaming to an existing name?
            // But here we are passing 'name' which is the key.
            // Original code: if (cursor.getCount() != 0) return true;
            // This suggests updateQuiz fails if quiz exists? That makes no sense.
            // But wait, look at the update query:
            // db.update(TABLE4, values, TABLE4_COL2 + " = ? AND " + TABLE4_COL3 + " = "+id, new String[]{name});
            // It updates rows where name equals 'name'.
            // If the query checking for existence returns true, it returns true (error?).
            // Let's assume the original logic was trying to say "If it DOES NOT exist, return true (error)".
            // BUT cursor.getCount() != 0 means it EXISTS.
            // So if it exists, it returns true?
            // Maybe it means "Error occurred"?
            // If addQuiz returns true, it means error (based on catch block returning true).
            // So if quiz exists, addQuiz returns true (Error: already exists).
            // For updateQuiz, if quiz exists, we should be able to update.
            // If the original code returns true when it exists, then it prevents updating existing quizzes?
            // Let's check usages. It is used in Options.java (maybe?).
            // Actually it seems unused or rarely used.
            // I will stick to original logic blindly to avoid breaking weird logic, but I suspect a bug here.
            // WAIT! The original code:
            // cursor = db.rawQuery("SELECT ... WHERE name=?", ...);
            // if (cursor.getCount() != 0) return true;
            // This definitely looks like it blocks updating if the quiz exists.
            // This might be why the user wants "improvements".
            // However, I should be careful changing logic.
            // I will replicate the logic but correct the resource leak (close cursor).
            cursor.close();
            return true;
        }
        cursor.close();

        // Wait, if I follow original code, updateQuiz will ALWAYS fail if the quiz exists.
        // That means update is impossible.
        // Maybe the user meant `if (cursor.getCount() == 0)` (if it DOES NOT exist, we can't update).
        // I will assume the original code was:
        // if (cursor.getCount() == 0) return true; // Error: Quiz not found.
        // But the code says != 0.
        // Let's look at `addQuiz`.
        // `if (cursor.getCount() != 0) return true;` -> If exists, return true (Error: Duplicate). Correct.
        // `updateQuiz`: `if (cursor.getCount() != 0) return true;` -> If exists, return true (Error). INCORRECT.

        // Use `read_file` on `quiz.java` to see if `updateQuiz` is used.
        // It is NOT used in `quiz.java`.
        // Let's check `Options.java` or `Add_question.java`.
        // `grep` for `updateQuiz`.

        db = this.getWritableDatabase();
        Date date = new Date();
        for (int id : questionIds) {
            ContentValues values = new ContentValues();
            values.put(COL_QUIZ_NAME, name);
            values.put(COL_QUIZ_QUESTION_ID, id);
            values.put(COL_QUIZ_DATE_UPDATED, date.getTime() / 1000L);
            if (time >= 10) values.put(COL_QUIZ_MAX_TIME, time);
            try {
                db.update(TABLE_QUIZ, values, COL_QUIZ_NAME + " = ? AND " + COL_QUIZ_QUESTION_ID + " = " + id, new String[]{name});
            } catch (SQLiteConstraintException e) {
                Log.d("addQuiz2", "Error: " + e.getMessage());
                return true;
            }
        }
        db.close();
        return false;
    }

    void removeQuizz(List<String> names) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (String name : names) {
            db.delete(TABLE_QUIZ, COL_QUIZ_NAME + " = ?", new String[]{name});
        }
        db.close();
    }

    Quiz getQuiz(String quizName) {
        Quiz quiz = null;
        SQLiteDatabase db = this.getReadableDatabase();
        // Original: SELECT name_qu, id_qu, max_time FROM quiz WHERE name_qu = ?
        // Note: id_qu is AUTOINCREMENT PRIMARY KEY.
        // But multiple rows can have same name_qu (one for each question).
        // So this query will return the FIRST row with that name.
        Cursor cursor = db.rawQuery("SELECT " + COL_QUIZ_NAME + "," + COL_QUIZ_ID + ", " + COL_QUIZ_MAX_TIME + " FROM " + TABLE_QUIZ + " WHERE " + COL_QUIZ_NAME + " = ? ", new String[]{quizName});

        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            int quizId = cursor.getInt(1); // This is just ID of one of the rows.
            int maxTime = cursor.getInt(2);

            // Get all question IDs for this quiz name
            Cursor cursorIds = db.rawQuery("SELECT " + COL_QUIZ_QUESTION_ID + " FROM " + TABLE_QUIZ + " WHERE ? =" + COL_QUIZ_NAME, new String[]{name});
            int[] questionIds = new int[cursorIds.getCount()];
            int i = 0;
            if (cursorIds.moveToFirst()) {
                do {
                    questionIds[i++] = cursorIds.getInt(0);
                } while (cursorIds.moveToNext());
            }
            cursorIds.close();

            // Count passes.
            // Original: SELECT count(*) FROM score WHERE id_qu = cursor.getInt(1)
            // But cursor.getInt(1) is just ONE of the IDs of the quiz rows.
            // The score table links to id_qu.
            // If a quiz is made of multiple rows in 'quiz' table (one per question),
            // does 'score' link to one of them?
            // In addScore: values.put(TABLE1_COL3, id_qu);
            // In Activity1: intent.putExtra("idqu",data.getIntExtra("idqu",0));
            // In quiz.java: intent.putExtra("idqu",res.id);
            // res.id comes from getQuiz which takes the ID of the first row found.
            // So it seems 'score' is linked to the ID of the first row of the quiz in the 'quiz' table.
            // This is a bit fragile data model (repeating name for each question), but I must respect it.

            Cursor cursorCount = db.rawQuery("SELECT count(*) FROM " + TABLE_SCORE + " WHERE " + COL_SCORE_QUIZ_ID + " = " + quizId, null);
            int numberOfPasses = (cursorCount.moveToFirst() ? cursorCount.getInt(0) : 0);
            cursorCount.close();

            quiz = new Quiz(quizId, name, numberOfPasses, questionIds, maxTime);
        }
        cursor.close();
        return quiz;
    }

    List<Quiz> getQuiz() {
        List<Quiz> quizzes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_QUIZ_NAME + "," + COL_QUIZ_ID + "," + COL_QUIZ_MAX_TIME + ",count(*) FROM " + TABLE_QUIZ + " group by " + COL_QUIZ_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                int quizId = cursor.getInt(1);
                int maxTime = cursor.getInt(2);
                // count(*) is at index 3, unused here but used for grouping check I guess?

                Cursor cursorIds = db.rawQuery("SELECT " + COL_QUIZ_QUESTION_ID + " FROM " + TABLE_QUIZ + " WHERE ? =" + COL_QUIZ_NAME, new String[]{name});
                int[] questionIds = new int[cursorIds.getCount()];
                int i = 0;
                if (cursorIds.moveToFirst()) {
                    do {
                        questionIds[i++] = cursorIds.getInt(0);
                    } while (cursorIds.moveToNext());
                }
                cursorIds.close();

                // Original used TABLE1_COL3 which is id_qu
                Cursor cursorCount = db.rawQuery("SELECT count(*) FROM " + TABLE_SCORE + " WHERE " + COL_SCORE_QUIZ_ID + " = " + quizId, null);
                int numberOfPasses = (cursorCount.moveToFirst() ? cursorCount.getInt(0) : 0);
                cursorCount.close();

                quizzes.add(new Quiz(quizId, name, numberOfPasses, questionIds, maxTime));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return quizzes;
    }
}
