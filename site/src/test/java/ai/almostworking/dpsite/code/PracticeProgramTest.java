package ai.almostworking.dpsite.code;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles and runs what a student could type on the practice page. */
class PracticeProgramTest {
    @TempDir
    Path dir;

    private String run(String text) throws Exception {
        PracticeProgram p = PracticeProgram.of(text);
        assertEquals("", p.problem());
        assertEquals(text.lines().count(), p.source().lines().limit(text.lines().count()).count());
        Path files = Files.createTempDirectory(dir, "run");
        Path a = Files.writeString(files.resolve(p.fileName()), p.source());
        Path b = Files.writeString(files.resolve(PracticeProgram.LAUNCHER + ".java"), p.launcher());
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, a.toString(), b.toString()), p.source() + p.launcher());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream before = System.out;
        System.setOut(new PrintStream(out, true));
        try (URLClassLoader loader = new URLClassLoader(new URL[] {files.toUri().toURL()})) {
            loader.loadClass(PracticeProgram.LAUNCHER).getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        } finally {
            System.setOut(before);
        }
        return out.toString().replace("\r", "");
    }

    @Test
    void examples() throws Exception {
        assertTrue(run(PracticeExamples.HELLO.code).endsWith("5 squared is 25\n"));
        assertEquals("[1, 2, 3, 4, 8, 9]\neven: [2, 4, 8]\n", run(PracticeExamples.STATEMENTS.code));
        assertEquals("best: 16\nmemo: [2, 7, 11, 11, 12, 16]\ncalls: 13\n", run(PracticeExamples.MEMO.code));
        assertTrue(run(PracticeExamples.TABLE.code).endsWith("row 2: [6, 8, 7]\n"));
    }

    @Test
    void findsMainInTheRightClass() throws Exception {
        assertEquals("7\n", run("class Box { int v = 7; }\nclass App {\n  static class In { }\n  static public void main(String... a) { System.out.println(new Box().v); }\n}"));
        assertEquals("a\n", run("// class Wrong { void main() {} }\npublic class Right { public static void main(String[] a) { String s = \"class X {\"; System.out.println('a'); } }"));
        assertEquals("1\n", run("class Helper { static void main(String[] a) { System.out.println(1); } }\npublic class Other { }"));
        assertEquals("P[x=1]\n", run("record P(int x) { }\npublic final class Go { public static void main(String[] args) throws Exception { System.out.println(new P(1)); } }"));
    }

    @Test
    void mainWithoutAClass() throws Exception {
        assertEquals("3\n", run("import java.util.stream.*;\n\nint twice(int x) { return 2 * x; }\n\nvoid main() {\n  System.out.println(twice(1) + 1);\n}"));
        assertEquals("[]\n", run("static void main(String[] args) { System.out.println(new ArrayList<>()); }"));
    }

    @Test
    void statements() throws Exception {
        assertEquals("2\n", run("System.out.println(1 + 1);"));
        assertEquals("[3]\n", run("import java.util.List;\n// a comment at the end\nSystem.out.println(List.of(3)); // here"));
    }

    @Test
    void exceptionsAreMarked() throws Exception {
        String out = run("System.out.print(\"before\");\nint[] a = {};\nSystem.out.println(a[0]);");
        assertTrue(out.startsWith("before\n" + PracticeProgram.EXCEPTION + "java.lang.ArrayIndexOutOfBounds"), out);
    }

    @Test
    void explainsWhatIsMissing() {
        assertTrue(PracticeProgram.of("  \n// nothing").problem().contains("Write some Java"));
        assertTrue(PracticeProgram.of("package a;\nclass A { }").problem().contains("package"));
        assertTrue(PracticeProgram.of("class A { int x; }").problem().contains("main"));
    }
}
