package ai.almostworking.dpsite;

import ai.almostworking.dpsite.home.CallsView;
import ai.almostworking.dpsite.home.MountainView;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import ai.almostworking.dpsite.player.Player;
import ai.almostworking.dpsite.reels.ReelView;
import ai.almostworking.dpsite.reels.Reels;
import ai.almostworking.dpsite.widgets.CallTree;
import ai.almostworking.dpsite.widgets.FollowParents;
import ai.almostworking.dpsite.widgets.GuessCells;
import ai.almostworking.dpsite.widgets.OutputChecker;
import ai.almostworking.dpsite.widgets.PickGroup;
import ai.almostworking.dpsite.widgets.Playground;
import ai.almostworking.dpsite.widgets.ProblemFilter;
import ai.almostworking.dpsite.widgets.Workshop;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.xml.NodeList;

/** Finds every element with a data-widget attribute and starts that widget in it. */
public final class Main {
    private static final int[] LESSON = {4, 8, 1, 9, 2, 3};

    public static void main(String[] args) {
        NodeList<? extends HTMLElement> hosts = Window.current().getDocument().querySelectorAll("[data-widget]");
        for (int k = 0; k < hosts.getLength(); k++) {
            HTMLElement host = hosts.item(k);
            switch (host.getAttribute("data-widget")) {
                case "mountain" -> new MountainView(host);
                case "calls" -> new CallsView(host);
                case "reel" -> new ReelView(host, Reels.of(level(host)), false);
                case "reel-controls" -> new ReelView(host, Reels.of(level(host)), true);
                case "reel-pause" -> ReelView.pauseButton(host);
                case "problem-filter" -> new ProblemFilter(host);
                case "playground" -> new Playground(host);
                case "lds-pick" -> new PickGroup(host, LESSON);
                case "lds-follow" -> new FollowParents(host, LESSON);
                case "lds-player" -> new Player(host, LESSON, nums -> new LargestDivisibleSubset(nums).frames(), 1, "len", "parent");
                case "lds-guess" -> new GuessCells(host, new int[] {2, 3, 4, 8, 9, 12, 27, 81});
                case "lds-check" -> new OutputChecker(host);
                case "lds-code" -> new Workshop(host);
                case "lds-tree" -> new CallTree(host);
                default -> throw new IllegalStateException("Unknown widget " + host.getAttribute("data-widget"));
            }
        }
    }

    private static int level(HTMLElement host) {
        return Integer.parseInt(host.getAttribute("data-level"));
    }
}
