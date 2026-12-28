package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.almostworking.dpsite.levels.RunCheck.Ending;
import ai.almostworking.dpsite.levels.RunCheck.Report;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;

/** Compiles a student's program and the lesson's Run class, runs them, and checks the output the way the page does. */
final class Programs {
    private Programs() { }

    static Report run(CodeLesson lesson, String source, Path dir) throws Exception {
        Path files = Files.createTempDirectory(dir, "run");
        Path a = Files.writeString(files.resolve(lesson.className() + ".java"), source);
        Path b = Files.writeString(files.resolve("Run.java"), lesson.runner(source));
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, a.toString(), b.toString()), source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream before = System.out;
        Ending ending = Ending.FINISHED;
        System.setOut(new PrintStream(out, true));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {files.toUri().toURL()})) {
            loader.loadClass("Run").getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } catch (java.lang.reflect.InvocationTargetException e) {
            ending = e.getCause() instanceof StackOverflowError ? Ending.TOO_DEEP : Ending.CRASHED;
        } finally {
            System.setOut(before);
        }
        return lesson.check(source, out.toString(), ending);
    }
}
