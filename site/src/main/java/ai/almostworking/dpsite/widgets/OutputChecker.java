package ai.almostworking.dpsite.widgets;

import ai.almostworking.dpsite.draw.Dom;
import ai.almostworking.dpsite.levels.OutputCheck;
import java.util.List;
import java.util.function.Function;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.HTMLTextAreaElement;

/** The student pastes the output of their own program and reads what is right and what isn't. */
public final class OutputChecker {
    /** What Largest Divisible Subset prints. */
    public static final String LDS_EXAMPLE = "nums:      1   2   3   4   8   9\nlen:       ...\nparent:    ...\nanswer: [...]";

    private final Function<String, List<OutputCheck.Finding>> checker;
    private final HTMLTextAreaElement box;
    private final HTMLElement results;

    /**
     * @param example  what the output looks like, shown in the empty box
     * @param checker  reads the output and says what is right and what isn't
     */
    public OutputChecker(HTMLElement host, String example, Function<String, List<OutputCheck.Finding>> checker) {
        this.checker = checker;
        host.setTextContent("");
        HTMLElement form = Dom.add(host, "form", "");
        HTMLElement label = Dom.add(form, "label", "");
        Dom.text(label, "Paste what your program printed");
        box = (HTMLTextAreaElement) Dom.add(form, "textarea", "");
        box.setRows(5);
        box.setAttribute("spellcheck", "false");
        box.setPlaceholder(example);
        Dom.text(Dom.add(form, "button", "primary"), "Check my output");
        results = Dom.add(host, "ul", "results");
        results.setAttribute("aria-live", "polite");
        form.onEvent("submit", e -> { e.preventDefault(); check(); });
    }

    private void check() {
        results.setTextContent("");
        for (OutputCheck.Finding f : checker.apply(box.getValue())) {
            HTMLElement li = Dom.add(results, "li", f.ok() ? "ok" : "todo");
            Dom.text(Dom.add(li, "strong", ""), f.ok() ? "Right" : "Look here");
            Dom.rich(Dom.add(li, "span", ""), f.full());
        }
    }
}
