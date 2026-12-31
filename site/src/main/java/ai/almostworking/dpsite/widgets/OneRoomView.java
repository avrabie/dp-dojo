package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.FormulaMaker.Reply;
import ai.almostworking.dpsite.levels.OneRoom;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;

/** Shows OneRoom: one room, a question about it, and what the student already knows. */
public final class OneRoomView {
    private final OneRoom model = new OneRoom();
    private final HTMLElement question;
    private final HTMLElement room;
    private final HTMLElement form;
    private final HTMLInputElement input;
    private final HTMLElement choices;
    private final HTMLElement message;
    private final HTMLElement known;
    private final HTMLElement showNext;

    public OneRoomView(HTMLElement host) {
        host.setTextContent("");
        question = Dom.add(host, "p", "question");
        room = Dom.add(host, "div", "one-room");
        form = Dom.add(host, "form", "guess");
        HTMLElement label = Dom.add(form, "label", "");
        Dom.text(label, "Health at the door:");
        input = (HTMLInputElement) Dom.add(label, "input", "");
        input.setAttribute("autocomplete", "off");
        Dom.text(Dom.add(form, "button", "primary"), "Check");
        form.onEvent("submit", e -> {
            e.preventDefault();
            check();
        });
        choices = Dom.add(host, "div", "choices");
        for (OneRoom.Choice c : OneRoom.CHOICES) Dom.button(choices, c.label(), "", () -> say(model.choose(c)));
        message = Dom.add(host, "p", "message");
        message.setAttribute("aria-live", "polite");
        Dom.text(Dom.add(host, "p", "soft"), "The health that you need at the door:");
        known = Dom.add(host, "div", "formula");
        HTMLElement bar = Dom.add(host, "div", "controls");
        showNext = Dom.button(bar, "Show me", "quiet", () -> say(model.showNext()));
        Dom.button(bar, "Start again", "quiet", () -> {
            model.restart();
            say(new Reply(true, ""));
        });
        say(new Reply(true, ""));
    }

    private void check() {
        String v = input.getValue().trim();
        say(v.matches("-?[0-9]{1,6}") ? model.number(Integer.parseInt(v)) : new Reply(false, "Write a whole number."));
    }

    private void say(Reply reply) {
        Dom.rich(message, reply.text());
        message.setClassName("message" + (reply.text().isEmpty() ? "" : reply.good() ? " good" : " bad"));
        if (reply.good()) input.setValue("");
        int solved = model.solved();
        Dom.rich(question, model.question());
        Dom.text(room, model.room());
        form.setHidden(solved > 1);
        choices.getStyle().setProperty("display", solved == 2 ? "flex" : "none");
        known.setTextContent("");
        for (String line : model.known()) Dom.text(Dom.add(known, "p", ""), line);
        if (solved == 3) showNext.setAttribute("disabled", "");
        else showNext.removeAttribute("disabled");
    }
}
