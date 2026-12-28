package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.code.JavaRunner;
import ai.almostworking.dpsite.code.JavacErrors;
import ai.almostworking.dpsite.code.PracticeExamples;
import ai.almostworking.dpsite.code.PracticeProgram;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Icon;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLSelectElement;
import org.teavm.jso.dom.html.TextRectangle;

/** The practice page: an editor for any Java program, and a screen with what the program prints. */
public final class Playground {
    private static final String SAVED = "dpsite.practice.code";
    private static final int TIME_LIMIT = 15000;
    /** The divider stands in the middle of the 16 pixels between the editor and the output. */
    private static final int HALF_GAP = 8;

    private final Editor editor;
    private final HTMLElement runButton;
    private final HTMLElement undoButton;
    private final HTMLElement status;
    private final HTMLElement message;
    private final HTMLElement screen;
    private String replaced = "";

    public Playground(HTMLElement host) {
        HTMLElement tools = Dom.add(host, "div", "tools");
        runButton = Icon.RUN.button(tools, "Run", this::run);
        HTMLSelectElement examples = (HTMLSelectElement) Dom.add(tools, "select", "");
        examples.setAttribute("aria-label", "Open an example");
        option(examples, "", "Open an example");
        for (PracticeExamples e : PracticeExamples.values()) option(examples, e.name(), e.title);
        examples.onEvent("change", e -> {
            if (examples.getValue().isEmpty()) return;
            replace(PracticeExamples.valueOf(examples.getValue()).code);
            examples.setValue("");
        });
        Icon.CLEAR.button(tools, "Clear", () -> replace(""));
        undoButton = Icon.UNDO.button(tools, "Get my code back", () -> replace(replaced));
        undoButton.setHidden(true);
        status = Dom.add(tools, "span", "status");
        status.setAttribute("role", "status");

        HTMLElement place = Dom.add(host, "div", "editor-place");
        editor = new Editor(place, this::changed);
        Divider.Share width = new Divider.Share(host, "editor-width", "%", 25, 80, (x, y) -> {
            TextRectangle box = host.getBoundingClientRect();
            return 100 * (x - HALF_GAP - box.getLeft()) / box.getWidth();
        });
        new Divider(place, "between", "Width of the editor", () -> width).setUpright(true);
        HTMLElement side = Dom.add(host, "div", "screen");
        message = Dom.add(side, "p", "message");
        message.setAttribute("aria-live", "polite");
        screen = Dom.add(side, "pre", "");
        screen.setAttribute("tabindex", "0");
        screen.setAttribute("aria-label", "Output");

        host.onEvent("keydown", e -> {
            KeyboardEvent key = (KeyboardEvent) e;
            if (key.getKey().equals("Enter") && (key.isCtrlKey() || key.isMetaKey())) {
                e.preventDefault();
                if (!runButton.hasAttribute("disabled")) run();
            }
        });

        String saved = load(SAVED);
        editor.setText(saved == null || saved.isBlank() ? PracticeExamples.HELLO.code : saved);
        if (JavaRunner.isAvailable()) {
            say("", "Press Run, the green arrow, and the output appears here.");
        } else {
            say("bad", JavaRunner.isOpenedFromFile() ? "Run needs a web address, and you opened this page as a file. In a terminal, go to the folder with this page, start `jwebserver -p 8000`, and open `http://localhost:8000/practice.html`."
                    : "This browser is too old to run Java in the page.");
            runButton.setAttribute("disabled", "");
        }
    }

    private static void option(HTMLSelectElement select, String value, String text) {
        HTMLElement o = Dom.add(select, "option", "");
        o.setAttribute("value", value);
        Dom.text(o, text);
    }

    private void changed() {
        store(SAVED, editor.text());
        undoButton.setHidden(true);
    }

    private void replace(String text) {
        replaced = editor.text();
        editor.setText(text);
        store(SAVED, text);
        undoButton.setHidden(replaced.isBlank());
        editor.focus();
    }

    private void run() {
        PracticeProgram program = PracticeProgram.of(editor.text());
        Dom.text(screen, "");
        if (!program.problem().isEmpty()) {
            say("bad", program.problem());
            return;
        }
        say("", "");
        runButton.setAttribute("disabled", "");
        JavaRunner.run(program.fileName(), program.source(), PracticeProgram.LAUNCHER + ".java", program.launcher(), PracticeProgram.LAUNCHER, TIME_LIMIT,
                s -> Dom.text(status, switch (s) {
                    case "loading" -> "Getting the Java compiler. It is 4.5 MB, and only the first run needs it.";
                    case "compiling" -> "Compiling";
                    default -> "Running";
                }), this::showCompileError, this::showOutput, text -> {
                    finish();
                    say("bad", "The Java compiler in this page had a problem, not your code: " + text + ". Press Run to try again.");
                });
    }

    private void finish() {
        Dom.text(status, "");
        runButton.removeAttribute("disabled");
    }

    private void showCompileError(String file, int line, int column, String text) {
        finish();
        if (file.contains(PracticeProgram.LAUNCHER)) {
            say("bad", "Run couldn't call your `main` method. Write it as `public static void main(String[] args)`.");
            return;
        }
        String clean = text.trim().replace("\n", ", ").replaceAll(" +", " ");
        String why = JavacErrors.explain(text);
        say("bad", (line > 0 ? "Java stopped at line " + line + ": " : "Java stopped: ") + clean + (why.isEmpty() ? "" : clean.endsWith(".") ? " " + why : ". " + why));
        if (line > 0) editor.showError(line);
    }

    private void showOutput(String how, String output) {
        finish();
        int thrown = output.lastIndexOf("\n" + PracticeProgram.EXCEPTION);
        String printed = thrown < 0 ? output : output.substring(0, thrown);
        Dom.text(screen, printed);
        if (thrown >= 0) {
            say("bad", "Your program stopped with `" + output.substring(thrown + 1 + PracticeProgram.EXCEPTION.length()).trim() + "`.");
            return;
        }
        switch (how) {
            case "finished" -> say("good", printed.isEmpty() ? "Your program finished, but it printed nothing. Use `System.out.println(...)` to see a value." : "Your program finished.");
            case "slow" -> say("bad", "Your program was still running after " + TIME_LIMIT / 1000 + " seconds, so I stopped it. Look for a loop that never ends.");
            case "deep" -> say("bad", "A method keeps calling itself and never stops. Look at its base case.");
            case "output" -> say("bad", "Your program printed far too much, so I stopped it.");
            default -> say("bad", "Your program stopped with an error.");
        }
    }

    private void say(String mood, String text) {
        message.setClassName("message " + mood);
        Dom.rich(message, text);
    }

    @JSBody(params = {"key", "value"}, script = "try { localStorage.setItem(key, value); } catch (e) { }")
    private static native void store(String key, String value);

    @JSBody(params = "key", script = "try { return localStorage.getItem(key); } catch (e) { return null; }")
    private static native String load(String key);
}
