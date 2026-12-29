package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.GridFormula;
import ai.almostworking.dpsite.levels.GridFormula.Join;
import ai.almostworking.dpsite.levels.GridFormula.Reply;
import ai.almostworking.dpsite.levels.GridFormula.Stage;
import org.teavm.jso.dom.html.HTMLElement;

/** Shows a GridFormula: a grid to click, the formula as it grows, and the question that comes next. */
public final class FormulaBuilder {
    private final HTMLElement[][] cells = new HTMLElement[GridFormula.ROWS][GridFormula.COLUMNS];
    private final HTMLElement grid;
    private final HTMLElement formula;
    private final HTMLElement question;
    private final HTMLElement choices;
    private final HTMLElement message;
    private final HTMLElement showNext;
    private GridFormula model = new GridFormula();

    public FormulaBuilder(HTMLElement host) {
        host.setTextContent("");
        question = Dom.add(host, "p", "question");
        grid = Dom.add(host, "div", "cells");
        for (int i = 0; i < GridFormula.ROWS; i++) {
            for (int j = 0; j < GridFormula.COLUMNS; j++) {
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
            model = new GridFormula();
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

        Dom.rich(question, switch (stage) {
            case MOVES -> "The robot stands on row `i`, column `j`. `f(i, j)` is the number of walks from there to the goal ★. What are the possibilities for the next move? Click the cells.";
            case JOIN -> "Suppose somebody already counted: 3 walks go on from the right cell, and 1 from the cell below. How do you get the number for the robot’s cell?";
            case STOPS -> "Your formula always asks two more cells. Who can answer without asking anybody? These two places. How many walks go on from each?";
            case DONE -> "The formula works for every cell. Each number is the one to its right plus the one below it.";
        });

        choices.setTextContent("");
        if (stage == Stage.JOIN) {
            for (Join j : Join.values()) Dom.button(choices, j.label, "", () -> say(model.join(j)));
        } else if (stage == Stage.STOPS || stage == Stage.DONE) {
            stop("On the goal:", model.goal(), true);
            stop("Outside the grid:", model.outside(), false);
        }

        formula.setTextContent("");
        Dom.text(Dom.add(formula, "p", ""), model.formula());
        if (stage == Stage.STOPS || stage == Stage.DONE) {
            Dom.text(Dom.add(formula, "p", ""), "f(goal) = " + (model.goal() < 0 ? "?" : model.goal()));
            Dom.text(Dom.add(formula, "p", ""), "f(outside) = " + (model.outside() < 0 ? "?" : model.outside()));
        }
        if (stage == Stage.DONE) showNext.setAttribute("disabled", "");
        else showNext.removeAttribute("disabled");
    }

    private void stop(String label, int chosen, boolean goal) {
        HTMLElement row = Dom.add(choices, "div", "stop");
        row.setAttribute("role", "group");
        row.setAttribute("aria-label", label);
        Dom.text(Dom.add(row, "span", ""), label);
        for (int k = 0; k <= 1; k++) {
            int value = k;
            HTMLElement b = Dom.button(row, "" + k, "quiet", () -> say(goal ? model.stops(value, model.outside()) : model.stops(model.goal(), value)));
            b.setAttribute("aria-pressed", "" + (chosen == k));
        }
    }

    private void cell(int i, int j, Stage stage, int[][] values) {
        HTMLElement c = cells[i][j];
        boolean robot = values == null && i == GridFormula.ROW && j == GridFormula.COLUMN;
        boolean goal = i == GridFormula.ROWS - 1 && j == GridFormula.COLUMNS - 1;
        boolean found = values == null && model.found(i, j);
        String text = values != null ? "" + values[i][j] : robot ? "i, j" : stage == Stage.JOIN && found ? i == GridFormula.ROW ? "3" : "1"
                : stage == Stage.STOPS && (found || robot) ? "?" : found ? i == GridFormula.ROW ? "→" : "↓" : goal ? "★" : "";
        Dom.text(c, text);
        c.setClassName(robot ? "robot" : found ? "found" : goal ? "goal" : "");
        c.setAttribute("aria-label", "row " + i + ", column " + j + (robot ? ", the robot" : goal ? ", the goal" : "") + (found || values != null ? ": " + text : ""));
        // The numbers appear in the order in which they can be worked out, from the goal back to the start
        c.getStyle().setProperty("animation-delay", (GridFormula.ROWS + GridFormula.COLUMNS - 2 - i - j) * 90 + "ms");
        if (stage == Stage.MOVES) c.removeAttribute("disabled");
        else c.setAttribute("disabled", "");
    }
}
