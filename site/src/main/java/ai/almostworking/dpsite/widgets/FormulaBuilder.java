package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.FormulaMaker;
import ai.almostworking.dpsite.levels.FormulaMaker.Join;
import ai.almostworking.dpsite.levels.FormulaMaker.Possibility;
import ai.almostworking.dpsite.levels.FormulaMaker.Reply;
import ai.almostworking.dpsite.levels.FormulaMaker.Stage;
import ai.almostworking.dpsite.levels.FormulaMaker.Stop;
import org.teavm.jso.dom.html.HTMLElement;

/** Shows a FormulaMaker: a board to click, the formula as it grows, and the question that comes next. */
public final class FormulaBuilder {
    private final FormulaMaker model;
    private final HTMLElement[][] cells;
    private final HTMLElement grid;
    private final HTMLElement formula;
    private final HTMLElement question;
    private final HTMLElement choices;
    private final HTMLElement message;
    private final HTMLElement showNext;

    public FormulaBuilder(HTMLElement host, FormulaMaker model) {
        this.model = model;
        cells = new HTMLElement[model.rows][model.columns];
        host.setTextContent("");
        question = Dom.add(host, "p", "question");
        grid = Dom.add(host, "div", "cells");
        grid.getStyle().setProperty("grid-template-columns", "repeat(" + model.columns + ", minmax(0, 60px))");
        for (int i = 0; i < model.rows; i++) {
            for (int j = 0; j < model.columns; j++) {
                int row = i;
                int column = j;
                cells[i][j] = Dom.button(grid, "", "", () -> say(model.move(row, column)));
            }
        }
        choices = Dom.add(host, "div", "choices");
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        Dom.text(Dom.add(host, "p", "soft"), "Your formula so far:");
        formula = Dom.add(host, "div", "formula");
        HTMLElement bar = Dom.add(host, "div", "controls");
        showNext = Dom.button(bar, "Show me", "quiet", () -> say(model.showNext()));
        Dom.button(bar, "Start again", "quiet", () -> {
            model.restart();
            say(new Reply(true, ""));
        });
        say(new Reply(true, ""));
    }

    private void say(Reply reply) {
        Dom.rich(message, reply.text());
        message.setClassName("message" + (reply.text().isEmpty() ? "" : reply.good() ? " good" : " bad"));
        draw();
    }

    private void draw() {
        Stage stage = model.stage();
        int[][] values = model.fill();
        grid.setClassName("cells" + (values == null ? "" : " filled"));
        for (int i = 0; i < cells.length; i++) for (int j = 0; j < cells[i].length; j++) cell(i, j, stage, values);
        Dom.rich(question, model.question());

        boolean stops = stage == Stage.STOPS || stage == Stage.DONE;
        choices.setTextContent("");
        if (stage == Stage.JOIN) for (Join j : model.joins) Dom.button(choices, j.label(), "", () -> say(model.join(j)));
        formula.setTextContent("");
        Dom.text(Dom.add(formula, "p", ""), model.formula());
        for (int k = 0; stops && k < model.stops.size(); k++) {
            stop(k);
            Dom.text(Dom.add(formula, "p", ""), model.stops.get(k).name() + " = " + (model.chosen(k) == null ? "?" : "" + model.chosen(k)));
        }
        if (stage == Stage.DONE) showNext.setAttribute("disabled", "");
        else showNext.removeAttribute("disabled");
    }

    private void stop(int index) {
        Stop stop = model.stops.get(index);
        HTMLElement row = Dom.add(choices, "div", "stop");
        row.setAttribute("role", "group");
        row.setAttribute("aria-label", stop.label());
        Dom.text(Dom.add(row, "span", ""), stop.label());
        Integer chosen = model.chosen(index);
        for (int answer : stop.choices()) {
            HTMLElement b = Dom.button(row, "" + answer, "quiet", () -> say(model.stop(index, answer)));
            b.setAttribute("aria-pressed", "" + (chosen != null && chosen == answer));
        }
    }

    private void cell(int i, int j, Stage stage, int[][] values) {
        HTMLElement c = cells[i][j];
        boolean here = values == null && i == model.row && j == model.column;
        Possibility found = values == null ? model.found(i, j) : null;
        String board = model.text(i, j);
        boolean goal = board.equals("★");
        String text = values != null ? "" + values[i][j]
                : stage == Stage.STOPS && (here || found != null) ? "?"
                : here ? model.here
                : found == null ? board
                : stage == Stage.JOIN ? "" + found.known() : found.mark();
        Dom.text(c, text);
        c.setClassName(here ? "robot" : found != null ? "found" : goal ? "goal" : "");
        c.setAttribute("aria-label", (model.rows == 1 ? "place " + j : "row " + i + ", column " + j) + (here ? ", you stand here" : goal ? ", the goal" : "") + (here || text.isEmpty() || text.equals("★") ? "" : ": " + text));
        // The numbers appear in the order in which they can be worked out, from the end back to the start
        c.getStyle().setProperty("animation-delay", (model.rows + model.columns - 2 - i - j) * 90 + "ms");
        if (stage == Stage.MOVES) c.removeAttribute("disabled");
        else c.setAttribute("disabled", "");
    }
}
