package ai.almostworking.dpsite.formulas;

import ai.almostworking.dpsite.code.Highlighter;
import ai.almostworking.dpsite.draw.Dom;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.Element;

/**
 * Plays a formula with two questions next to its code. Each call has a place for each of its two variables, because one
 * question mark can't show which line is running. The first is blue and the second is amber, everywhere.
 */
final class ChoiceView {
    private final ChoiceRun run;
    private final HTMLElement[] lines;
    private final HTMLElement[] notes;
    private final ChoiceDrawing drawing;
    private final HTMLElement stage;
    private final Element picture;
    private final HTMLElement message;

    ChoiceView(HTMLElement host, Formula formula, Choice choice) {
        run = new ChoiceRun(choice);
        drawing = ChoiceDrawing.of(run);
        Dom.text(Dom.add(host, "p", "example"), formula.example() + ".");

        HTMLElement pre = Dom.add(host, "pre", choice instanceof Choice.Bag ? "running long" : "running");
        String[] code = formula.code().strip().split("\n");
        lines = new HTMLElement[code.length];
        notes = new HTMLElement[code.length];
        for (int k = 0; k < code.length; k++) {
            HTMLElement line = lines[k] = Dom.add(pre, "span", "");
            Highlighter.split(code[k], (kind, text) -> Dom.text(Dom.add(line, "span", kind.isEmpty() ? "" : "java-" + kind), text));
            notes[k] = Dom.add(line, "span", "note");
        }

        stage = Dom.add(host, "div", "stage choice");
        picture = Dom.svg(stage, "svg", "viewBox", "0 0 " + drawing.width + " " + drawing.height, "role", "img", "aria-label",
                "The calls, with " + choice.first + " and " + choice.second + " for each one", "style", "min-width:520px;max-width:" + drawing.width * 1.15 + "px");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");

        new StepPlayer(host, stage, run.moments.size(), "Answer: " + run.answer(), this::show, this::millis);
        long plain = formula.model().solve().plainCalls();
        Dom.text(Dom.add(host, "p", "soft"), plain > run.answers()
                ? "The picture looks up an answer that it found before. The code above has no memo, so it works it out again: " + plain + " calls, where "
                + run.answers() + " answers are enough."
                : "This example is too small to ask the same thing twice. Larger ones do, and then a memo helps.");
    }

    /** The way out says the same for each house. The way back is where the reader has to think. */
    private int millis(int position) {
        return run.moments.get(position).line() == Choice.Line.FIRST && position > 0 ? 1500 : 2800;
    }

    private void show(int position) {
        ChoiceRun.Moment m = run.moments.get(position);
        Dom.rich(message, m.message());
        code(m);
        drawing.draw(picture, m);
        // On a narrow screen only a part of the picture is there: keep the running call in it
        stage.setScrollLeft((int) (drawing.across(m.call()) * stage.getScrollWidth() - stage.getClientWidth() / 2.0));
    }

    /** The line that runs, and what the variables hold in this call. */
    private void code(ChoiceRun.Moment m) {
        Choice choice = run.choice;
        int s = m.call();
        Integer first = m.first()[s];
        Integer second = m.second()[s];
        Choice.Line before = null;
        for (int k = 0; k < lines.length; k++) {
            Choice.Line line = choice.lineOf(k);
            lines[k].setClassName(line == null || line != m.line() ? "" : line == Choice.Line.FIRST ? "on skip" : line == Choice.Line.SECOND ? "on take" : "on");
            String note = "";
            if (k == 0) note = choice.variables(s);
            else if (line != null && line != before) {
                note = switch (line) {
                    case STOP -> m.line() == Choice.Line.STOP ? "yes, 0" : "";
                    case FIRST -> m.line() == Choice.Line.STOP ? "" : first == null ? "?" : "" + first;
                    case HEAVY -> m.line() == Choice.Line.HEAVY ? "yes, " + first : "";
                    case SECOND -> first == null || m.line() == Choice.Line.HEAVY ? "" : choice.secondText(s, second, " ");
                    case BEST -> second == null ? "" : choice.bestText(s, first, second);
                    case DONE -> "";
                };
            }
            before = line;
            Dom.text(notes[k], note.isEmpty() ? "" : "  // " + note);
        }
    }
}
