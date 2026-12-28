package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.code.JavaRunner;
import ai.almostworking.dpsite.code.JavacErrors;
import ai.almostworking.dpsite.draw.ArrayView;
import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.draw.Icon;
import ai.almostworking.dpsite.levels.CodeLesson;
import ai.almostworking.dpsite.levels.RunCheck;
import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.NodeList;

/**
 * The student writes the solution here, one step at a time, and runs it.
 * The code is in a panel that slides in from the right. It covers half of the window, so that the lesson stays
 * readable, or all of it. In the full view the text of the step moves into the panel.
 * The page holds the text of every step in an element with data-step. Inside it, every element with class "hint"
 * is one hint, in the order in which they are shown. This class decides which step and how many hints are visible.
 */
public final class Workshop {
    private static final String SAVED_VIEW = "dpsite.code.view";
    /** The middle of the inner divider is this many pixels away from the border that it moves. See .divider.inner. */
    private static final int BESIDE = 4;

    /** How much of the window the code panel takes. The names are also css classes on the body. */
    private enum View { CLOSED, HALF, FULL }

    private final CodeLesson lesson;
    /** Where the browser keeps the code and the step of this lesson. */
    private final String saved;
    private final String savedStep;

    private final HTMLElement body;
    private final HTMLElement host;
    private final HTMLElement guide;
    private final HTMLElement side;
    private final HTMLElement panel;
    private final HTMLElement openTab;
    private final HTMLElement openButton;
    private final HTMLElement stepTitle;
    private final HTMLElement sizeButton;
    private final HTMLElement hintList;
    /** Between the editor and the result. */
    private final Divider inner;
    private View view = View.CLOSED;

    private final Editor editor;
    private final HTMLElement runButton;
    private final HTMLElement status;
    private final HTMLElement picture;
    private final HTMLElement caption;
    private final HTMLElement feedback;
    private final HTMLElement why;
    private final HTMLElement console;
    private final HTMLElement consoleText;
    private final HTMLElement hintButton;
    private final HTMLElement checkpointButton;
    private final HTMLElement doneButton;
    private final HTMLElement undoButton;
    private final HTMLElement[] tabs;
    private final HTMLElement[] panels;
    private final List<List<HTMLElement>> hints = new ArrayList<>();
    private final int[] hintsShown;

    private int selected;
    /** The first step that the last run found not right yet. */
    private int reached;
    /** The first step that the student hasn't called done. Run may disagree, and then Run wins. */
    private int claimed;
    private String pendingWhy = "";
    private String replaced;
    private int replacedStep;
    private int replacedReached;

    public Workshop(HTMLElement host, CodeLesson lesson) {
        this.host = host;
        this.lesson = lesson;
        saved = "dpsite." + lesson.key() + ".code";
        savedStep = "dpsite." + lesson.key() + ".step";
        tabs = new HTMLElement[lesson.steps()];
        panels = new HTMLElement[lesson.steps()];
        hintsShown = new int[lesson.steps()];
        body = Window.current().getDocument().getBody();
        guide = host.querySelector(".guide");

        panel = Dom.add(body, "aside", "code-panel");
        panel.setAttribute("aria-label", "Your code");
        HTMLElement bar = Dom.add(panel, "div", "panel-bar");
        runButton = Icon.RUN.button(bar, "Run", this::run);
        stepTitle = Dom.button(bar, "", "step-title", () -> guide.scrollIntoView());
        stepTitle.setAttribute("title", "Read this step in the lesson");
        undoButton = Icon.UNDO.button(bar, "Get my code back", this::undoReplace);
        undoButton.setHidden(true);
        Icon.START_OVER.button(bar, "Start over", this::startOver);
        sizeButton = Icon.MAXIMIZE.button(bar, "Maximize", () -> setView(view == View.FULL ? View.HALF : View.FULL));
        sizeButton.getClassList().add("size");
        Icon.CLOSE.button(bar, "Close", () -> setView(View.CLOSED));

        side = Dom.add(panel, "div", "panel-side");
        HTMLElement code = Dom.add(panel, "div", "panel-code");
        HTMLElement result = Dom.add(side, "div", "result");

        openTab = Dom.button(body, "Code", "open-tab", () -> setView(View.HALF));
        openTab.setAttribute("aria-label", "Open the code panel");
        openButton = Dom.button(host, "Open the code", "primary", () -> setView(View.HALF));

        HTMLElement tabRow = Dom.el("div", "step-tabs");
        tabRow.setAttribute("role", "group");
        tabRow.setAttribute("aria-label", "Steps");
        guide.insertBefore(tabRow, guide.getFirstChild());
        NodeList<? extends HTMLElement> steps = guide.querySelectorAll("[data-step]");

        feedback = Dom.add(result, "p", "message");
        feedback.setAttribute("aria-live", "polite");
        console = Dom.add(result, "div", "output");
        Dom.text(Dom.add(console, "h4", ""), "Output");
        consoleText = Dom.add(console, "pre", "");
        consoleText.setAttribute("tabindex", "0");
        console.setHidden(true);
        picture = Dom.add(result, "div", "stage");
        picture.setHidden(true);
        caption = Dom.add(result, "p", "soft caption");
        why = Dom.add(result, "p", "message why");
        why.setHidden(true);
        hintList = Dom.add(result, "div", "hints");
        HTMLElement help = Dom.add(result, "div", "controls");
        hintButton = Dom.button(help, "Give me a hint", "", this::nextHint);
        checkpointButton = Dom.button(help, "", "quiet", this::takeSolution);
        doneButton = Dom.button(help, "I\u2019ve done this", "quiet", this::markDone);

        for (int k = 0; k < lesson.steps(); k++) {
            int step = k;
            panels[k] = steps.item(k);
            tabs[k] = Dom.button(tabRow, "" + k, "quiet", () -> select(step));
            List<HTMLElement> list = new ArrayList<>();
            NodeList<? extends HTMLElement> found = panels[k].querySelectorAll(".hint");
            for (int h = 0; h < found.getLength(); h++) list.add(found.item(h));
            for (HTMLElement hint : list) hintList.appendChild(hint);
            hints.add(list);
        }

        editor = new Editor(code, () -> { store(saved, editorText()); hideUndo(); });
        status = Dom.add(code, "p", "status");
        status.setAttribute("role", "status");

        Window window = Window.current();
        Divider.Share codeWidth = new Divider.Share(body, "code-width", "vw", 20, 80, (x, y) -> 100 - 100 * x / window.getInnerWidth());
        Divider.Share resultHeight = new Divider.Share(body, "result-height", "vh", 15, 80, (x, y) -> 100 - 100 * (y - BESIDE) / window.getInnerHeight());
        Divider.Share resultWidth = new Divider.Share(body, "result-width", "vw", 18, 70, (x, y) -> 100 * (x - BESIDE) / window.getInnerWidth());
        new Divider(panel, "edge", "Width of the code panel", () -> codeWidth).setUpright(true);
        inner = new Divider(code, "inner", "Size of the editor", () -> isSideBySide() ? resultWidth : resultHeight);
        panel.onEvent("keydown", e -> {
            KeyboardEvent key = (KeyboardEvent) e;
            if (key.getKey().equals("Enter") && (key.isCtrlKey() || key.isMetaKey())) {
                e.preventDefault();
                if (!runButton.hasAttribute("disabled")) run();
            }
        });

        String kept = load(saved);
        boolean fresh = kept == null || kept.isBlank();
        editor.setText(fresh ? lesson.solvedUpTo(0) : kept);
        int start = fresh ? 0 : savedStep();
        claimed = start;
        if (JavaRunner.isAvailable()) {
            say("", "Read step " + start + ", change the code, and press Run, the green arrow.");
        } else if (JavaRunner.isOpenedFromFile()) {
            say("bad", "Run needs a web address, and you opened this page as a file. In a terminal, go to the folder with this page, start `jwebserver -p 8000`, and open `http://localhost:8000`.");
        } else {
            say("bad", "This browser is too old to run Java in the page. Use your own editor, and paste your output below.");
        }
        enable(runButton, JavaRunner.isAvailable());
        select(start);
        // A wide window opens the way the student left it. A small one starts with the lesson.
        setView("HALF".equals(load(SAVED_VIEW)) && !isNarrow() ? View.HALF : View.CLOSED, false);
    }

    private void setView(View next) {
        setView(next, true);
    }

    private void setView(View next, boolean moveFocus) {
        View before = view;
        view = next == View.HALF && isNarrow() ? View.FULL : next;
        store(SAVED_VIEW, view == View.CLOSED ? "CLOSED" : "HALF");
        body.getClassList().remove("code-half");
        body.getClassList().remove("code-full");
        if (view != View.CLOSED) body.getClassList().add(view == View.FULL ? "code-full" : "code-half");
        if (view == View.CLOSED) panel.setAttribute("inert", "");
        else panel.removeAttribute("inert");

        if (view == View.FULL) side.insertBefore(guide, side.getFirstChild());
        else host.insertBefore(guide, openButton);

        if (view == View.FULL) Icon.SHRINK.show(sizeButton, "Show the lesson");
        else Icon.MAXIMIZE.show(sizeButton, "Maximize");
        inner.setUpright(isSideBySide());
        openTab.setHidden(view != View.CLOSED);
        openButton.setHidden(view != View.CLOSED);
        if (!moveFocus) return;
        if (view == View.CLOSED) focusInPlace(openTab);
        else if (before == View.CLOSED && !isNarrow()) editor.focus();
    }

    /** In the full view of a wide window, the result stands left of the editor. Otherwise it is under it. */
    private boolean isSideBySide() {
        return view == View.FULL && !isNarrow();
    }

    private String editorText() {
        return editor.text();
    }

    private void select(int step) {
        selected = step;
        store(savedStep, "" + step);
        for (int k = 0; k < lesson.steps(); k++) {
            panels[k].setHidden(k != step);
            tabs[k].setAttribute("aria-pressed", "" + (k == step));
            tabs[k].setClassName("quiet" + (k < reached ? " solved" : ""));
            tabs[k].setAttribute("aria-label", "Step " + k + (k < reached ? ", solved" : ""));
            for (int h = 0; h < hints.get(k).size(); h++) hints.get(k).get(h).setHidden(k != step || h >= hintsShown[k]);
        }
        Dom.text(stepTitle, panels[step].querySelector("h3").getTextContent());
        updateHintButton();
    }

    private void updateHintButton() {
        int left = hints.get(selected).size() - hintsShown[selected];
        boolean aboutTheirCode = !pendingWhy.isEmpty();
        boolean solved = reached == lesson.steps();
        hintButton.setHidden(solved || left == 0 && !aboutTheirCode);
        Dom.text(hintButton, aboutTheirCode ? "What did I do wrong?" : left == 1 ? "Show the solution" : hintsShown[selected] == 0 ? "Give me a hint" : "Another hint");
        checkpointButton.setHidden(solved || left > 0);
        Dom.text(checkpointButton, "Put the solution of step " + selected + " in the editor");
        doneButton.setHidden(solved);
    }

    /** The student says that this step is finished, for example in their own editor. We believe them. */
    private void markDone() {
        if (selected == lesson.steps() - 1) {
            say("", JavaRunner.isAvailable() ? "That was the last step. Press Run to check the whole program."
                    : "That was the last step. " + lesson.checkElsewhere());
            intoView(feedback);
            return;
        }
        moveTo(selected + 1, "Now do step " + (selected + 1) + ".");
    }

    private void takeSolution() {
        int step = selected;
        replace(lesson.solvedUpTo(step + 1));
        if (step < lesson.steps() - 1) {
            moveTo(step + 1, "The solution of step " + step + " is in the editor. Now do step " + (step + 1) + ".");
        } else {
            say("good", "The finished program is in the editor.");
        }
        // Running it draws the arrays, so the student sees what the step changed.
        if (JavaRunner.isAvailable()) run();
    }

    private void startOver() {
        replace(lesson.solvedUpTo(0));
        reached = 0;
        claimed = 0;
        moveTo(0, "This is the starter again. Do step 0. The curved arrow at the top brings your code back.");
    }

    private void undoReplace() {
        int step = replacedStep;
        int right = replacedReached;
        replace(replaced);
        reached = right;
        moveTo(step, "Your code is back, at step " + step + ".");
    }

    private void moveTo(int step, String message) {
        claimed = Math.max(claimed, step);
        clearResult();
        say("", message);
        select(step);
        editor.reveal("TODO step " + step);
        showStep();
    }

    private void clearResult() {
        why.setHidden(true);
        pendingWhy = "";
        picture.setHidden(true);
        Dom.text(caption, "");
        console.setHidden(true);
    }

    /** Brings the text of the step into view. In the half view it is in the lesson, on the left. */
    private void showStep() {
        side.setScrollTop(0);
        if (view == View.HALF) intoView(guide);
    }

    private int savedStep() {
        String s = load(savedStep);
        return s != null && s.matches("[0-" + (lesson.steps() - 1) + "]") ? Integer.parseInt(s) : 0;
    }

    private void nextHint() {
        if (!pendingWhy.isEmpty()) {
            Dom.rich(why, pendingWhy);
            why.setHidden(false);
            pendingWhy = "";
            updateHintButton();
            intoView(why);
            return;
        }
        hintsShown[selected]++;
        select(selected);
        intoView(hintButton.isHidden() ? checkpointButton : hintButton);
    }

    private void replace(String text) {
        replaced = editor.text();
        replacedStep = selected;
        replacedReached = reached;
        editor.setText(text);
        store(saved, text);
        undoButton.setHidden(false);
    }

    private void hideUndo() {
        undoButton.setHidden(true);
    }

    private void run() {
        String source = editor.text();
        if (!source.contains("class " + lesson.className())) {
            say("bad", "Keep the class name `" + lesson.className() + "`, because Run looks for it.");
            return;
        }
        if (source.replaceAll("\\s+", " ").trim().startsWith("package ")) {
            say("bad", "Remove the `package` line. The code in this page has no package.");
            return;
        }
        setRunning(true);
        JavaRunner.run(lesson.className() + ".java", source, "Run.java", lesson.runner(source), "Run", 2000,
                this::showStatus, this::showCompileError, (how, output) -> showResult(source, how, output), this::showFailure);
    }

    /** While a program runs, the buttons that change the step wait, because the result also changes the step. */
    private void setRunning(boolean running) {
        enable(runButton, !running);
        enable(checkpointButton, !running);
        enable(doneButton, !running);
    }

    private void showStatus(String s) {
        Dom.text(status, switch (s) {
            case "loading" -> "Getting the Java compiler. It is 4.5 MB, and only the first run needs it.";
            case "compiling" -> "Compiling";
            default -> "Running";
        });
    }

    private void finish() {
        Dom.text(status, "");
        setRunning(false);
        side.setScrollTop(view == View.FULL ? feedback.getOffsetTop() - 20 : 0);
        why.setHidden(true);
        pendingWhy = "";
    }

    private void showCompileError(String file, int line, int column, String message) {
        finish();
        clearResult();
        if (file.contains("Run.java")) {
            say("bad", "Run couldn't call your method. Keep `" + lesson.signature() + "` as it was in the starter, without `private`.");
        } else {
            say("bad", (line > 0 ? "Java stopped at line " + line + ": " : "Java stopped: ") + message.trim().replace("\n", ", ").replaceAll(" +", " "));
            pendingWhy = JavacErrors.explain(message);
            if (line > 0) editor.showError(line);
        }
        updateHintButton();
    }

    private void showFailure(String message) {
        finish();
        say("bad", "The Java compiler in this page had a problem, not your code: " + message + ". Press Run to try again.");
        updateHintButton();
    }

    private void showResult(String source, String how, String output) {
        finish();
        RunCheck.Report r = lesson.check(source, output, switch (how) {
            case "finished" -> RunCheck.Ending.FINISHED;
            case "slow" -> RunCheck.Ending.TOO_SLOW;
            case "deep" -> RunCheck.Ending.TOO_DEEP;
            case "output" -> RunCheck.Ending.TOO_MUCH_OUTPUT;
            default -> RunCheck.Ending.CRASHED;
        });
        int before = reached;
        reached = r.step();
        boolean solved = reached == lesson.steps();
        boolean untouched = source.contains("TODO step " + reached);

        if (solved) {
            say("good", r.message() + " You solved " + lesson.title() + ".");
        } else if (untouched && reached < claimed) {
            say("bad", "Step " + reached + " isn't in the editor yet. Add it first, because the next steps need it.");
        } else if (untouched) {
            say(reached > 0 ? "good" : "", (reached > 0 ? "Step " + (reached - 1) + " is right. " : "Your program runs. ") + lesson.beforeStep(reached) + "Now do step " + reached + ".");
        } else {
            say("bad", r.message());
            pendingWhy = r.why();
        }
        drawRows(r);
        Dom.text(consoleText, !r.console().isEmpty() ? r.console() : output.contains("@main") ? "Your program printed nothing." : "Run stopped before your main method started.");
        console.setHidden(false);

        int shown = selected;
        select(solved ? lesson.steps() - 1 : reached);
        // Leave the editor where it is when the student kept typing during the run.
        if ((reached > before || untouched) && source.equals(editor.text())) editor.reveal("TODO step " + reached);
        if (selected != shown) showStep();
    }

    /** Draws what the student's own program printed. */
    private void drawRows(RunCheck.Report r) {
        CodeLesson.Picture p = lesson.picture(r);
        if (p == null) {
            picture.setHidden(true);
            Dom.text(caption, "");
            return;
        }
        picture.setHidden(false);
        new ArrayView(picture, p.scene().nums.length, p.parentRow(), p.arrows(), p.rowNames()).render(p.scene());
        Dom.rich(caption, p.caption());
    }

    private void say(String mood, String text) {
        feedback.setClassName("message " + mood);
        Dom.rich(feedback, text);
    }

    private static void enable(HTMLElement button, boolean enabled) {
        if (enabled) button.removeAttribute("disabled");
        else button.setAttribute("disabled", "");
    }

    /** True when half of the window is too small for code. The css uses the same width. */
    @JSBody(script = "return window.innerWidth < 900;")
    private static native boolean isNarrow();

    @JSBody(params = "e", script = "e.focus({ preventScroll: true });")
    private static native void focusInPlace(HTMLElement e);

    /** Scrolls as little as possible, so the text around it stays where it is. */
    @JSBody(params = "e", script = "e.scrollIntoView({ block: 'nearest', behavior: 'smooth' });")
    private static native void intoView(HTMLElement e);

    @JSBody(params = {"key", "value"}, script = "try { localStorage.setItem(key, value); } catch (e) { }")
    private static native void store(String key, String value);

    @JSBody(params = "key", script = "try { return localStorage.getItem(key); } catch (e) { return null; }")
    private static native String load(String key);
}
