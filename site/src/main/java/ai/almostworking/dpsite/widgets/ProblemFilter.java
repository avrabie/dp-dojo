package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLInputElement;
import org.teavm.jso.dom.xml.NodeList;

/** Searches the list of problems, and can show only the ones with a lesson. Levels without a match disappear. */
public final class ProblemFilter {
    private final HTMLInputElement search;
    private final HTMLInputElement onlyLessons;
    private final HTMLElement found;
    private final NodeList<? extends HTMLElement> levels = Window.current().getDocument().querySelectorAll(".problem-level");

    public ProblemFilter(HTMLElement host) {
        search = (HTMLInputElement) Dom.add(host, "input", "");
        search.setType("search");
        search.setAttribute("placeholder", "Name, number or level");
        search.setAttribute("aria-label", "Search the problems");
        search.onEvent("input", e -> update());
        HTMLElement label = Dom.add(host, "label", "");
        onlyLessons = (HTMLInputElement) Dom.add(label, "input", "");
        onlyLessons.setType("checkbox");
        onlyLessons.onEvent("change", e -> update());
        label.appendChild(Window.current().getDocument().createTextNode("Only with a lesson"));
        found = Dom.add(host, "p", "found");
        found.setAttribute("role", "status");
        update();
    }

    private void update() {
        // "level 9" is one word, so that it doesn't find every 9.
        String[] words = search.getValue().trim().toLowerCase().replaceAll("level\\s+(\\d+)", "level-$1-").split("\\s+");
        int shown = 0;
        for (int k = 0; k < levels.getLength(); k++) {
            HTMLElement level = levels.item(k);
            String levelText = level.getAttribute("id") + "- level " + level.querySelector("h2").getTextContent();
            NodeList<? extends HTMLElement> problems = level.querySelectorAll(".problem");
            int here = 0;
            for (int p = 0; p < problems.getLength(); p++) {
                HTMLElement problem = problems.item(p);
                String text = (levelText + " " + problem.querySelector(".no").getTextContent() + " " + problem.querySelector("h3").getTextContent()).toLowerCase();
                boolean match = !onlyLessons.isChecked() || problem.getClassList().contains("here");
                for (String word : words) match &= text.contains(word);
                problem.setHidden(!match);
                if (match) here++;
            }
            level.setHidden(here == 0);
            shown += here;
        }
        Dom.text(found, shown == 0 ? "No problem matches." : shown + (shown == 1 ? " problem" : " problems"));
    }
}
