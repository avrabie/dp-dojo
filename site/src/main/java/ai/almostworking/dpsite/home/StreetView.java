package ai.almostworking.dpsite.home;

import ai.almostworking.dpsite.draw.Dom;
import org.teavm.jso.dom.html.HTMLElement;

/** Lets the visitor solve the street one house at a time. The houses after the current one are already solved. */
public final class StreetView {
    private final Street street = new Street(4, 9, 3, 1, 8, 2);
    private final HTMLElement[] houses = new HTMLElement[street.money.length];
    private final HTMLElement[] answers = new HTMLElement[street.money.length];
    private final HTMLElement message;
    private final HTMLElement skip;
    private final HTMLElement rob;
    private final HTMLElement again;
    private int now;

    public StreetView(HTMLElement host) {
        HTMLElement row = Dom.add(host, "div", "street-row");
        for (int i = 0; i < houses.length; i++) {
            houses[i] = Dom.add(row, "div", "");
            Dom.text(Dom.add(houses[i], "span", "house"), "" + street.money[i]);
            answers[i] = Dom.add(houses[i], "span", "answer");
        }
        Dom.text(Dom.add(host, "p", "street-key"), "Below each house: the most money from there to the end of the street.");
        message = Dom.add(host, "p", "street-message");
        message.setAttribute("aria-live", "polite");
        HTMLElement buttons = Dom.add(host, "div", "street-buttons");
        skip = Dom.button(buttons, "", "", () -> choose(false));
        rob = Dom.button(buttons, "", "", () -> choose(true));
        again = Dom.button(buttons, "Again", "", this::start);
        start();
    }

    private void start() {
        now = houses.length - 1;
        show(street.question(now));
    }

    private void choose(boolean robs) {
        String said = street.answer(now, robs);
        if (robs != street.robs(now)) {
            Dom.text(message, said);
            return;
        }
        now--;
        show(now < 0 ? street.end() : said + " " + street.question(now));
        if (now < 0) again.focus();
    }

    private void show(String text) {
        Dom.text(message, text);
        boolean[] plan = street.plan();
        for (int i = 0; i < houses.length; i++) {
            houses[i].setClassName(now < 0 ? plan[i] ? "solved robbed" : "solved" : i == now ? "now" : i > now ? "solved" : "later");
            Dom.text(answers[i], i > now ? "" + street.best(i) : i == now ? "?" : "");
        }
        boolean over = now < 0;
        hide(skip, over);
        hide(rob, over);
        hide(again, !over);
        if (over) return;
        Dom.text(skip, "Skip it: " + street.skip(now));
        Dom.text(rob, "Rob it: " + street.money[now] + " + " + street.best(now + 2));
    }

    private static void hide(HTMLElement e, boolean hidden) {
        if (hidden) e.setAttribute("hidden", "");
        else e.removeAttribute("hidden");
    }
}
