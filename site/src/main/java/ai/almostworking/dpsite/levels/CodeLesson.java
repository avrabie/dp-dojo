package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.draw.Scene;

/**
 * Everything the code panel needs to know about one lesson: the program the student completes, the program that
 * calls it, the check of what it printed, and the picture of the student's arrays.
 * The steps are marked in the code with comments that contain "TODO step N".
 */
public interface CodeLesson {
    /** Part of the keys under which the browser keeps the student's code and step. */
    String key();

    /** The name of the student's class. Run looks for it. */
    String className();

    /** The name of the problem, for "You solved ...". */
    String title();

    /** The method that the second class calls, as the starter declares it. */
    String signature();

    /** The number of steps. The program is finished when every step is solved. */
    int steps();

    /** The program with the first steps solved: 0 is the starter, steps() is the finished program. */
    String solvedUpTo(int steps);

    /** A second class, Run, that calls the student's methods and prints marks between the results. */
    String runner(String source);

    RunCheck.Report check(String source, String output, RunCheck.Ending ending);

    /** Said when the steps before this one are right and this one is still to do, before "Now do step N". */
    default String beforeStep(int step) {
        return "";
    }

    /** How to check the finished program in a browser that can't run it. */
    default String checkElsewhere() {
        return "To check it, paste your output under \u201cI prefer my own editor\u201d in the lesson.";
    }

    /** The student's own arrays, or null when there is nothing to draw. */
    Picture picture(RunCheck.Report report);

    /** What ArrayView draws, and the sentence under it. */
    record Picture(Scene scene, int parentRow, boolean arrows, String[] rowNames, String caption) { }
}
