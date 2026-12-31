package ai.almostworking.dpsite;

import ai.almostworking.dpsite.formulas.FormulaMap;
import ai.almostworking.dpsite.formulas.Formulas;
import ai.almostworking.dpsite.formulas.MaxSubarrayView;
import ai.almostworking.dpsite.formulas.ModelView;
import ai.almostworking.dpsite.home.CallsView;
import ai.almostworking.dpsite.home.MountainView;
import ai.almostworking.dpsite.home.StreetView;
import ai.almostworking.dpsite.levels.CallShape;
import ai.almostworking.dpsite.levels.HouseRobber;
import ai.almostworking.dpsite.levels.HrCheck;
import ai.almostworking.dpsite.levels.HrCode;
import ai.almostworking.dpsite.levels.LargestDivisibleSubset;
import ai.almostworking.dpsite.levels.LdsCode;
import ai.almostworking.dpsite.levels.Lessons;
import ai.almostworking.dpsite.levels.OutputCheck;
import ai.almostworking.dpsite.levels.PathCode;
import ai.almostworking.dpsite.levels.BagCode;
import ai.almostworking.dpsite.levels.StairsCode;
import ai.almostworking.dpsite.levels.SubarrayCode;
import ai.almostworking.dpsite.levels.SumCode;
import ai.almostworking.dpsite.levels.WordsCode;
import ai.almostworking.dpsite.player.Numbers;
import ai.almostworking.dpsite.player.Player;
import ai.almostworking.dpsite.reels.ReelView;
import ai.almostworking.dpsite.reels.Reels;
import ai.almostworking.dpsite.widgets.CallTree;
import ai.almostworking.dpsite.widgets.FollowParents;
import ai.almostworking.dpsite.widgets.FormulaBuilder;
import ai.almostworking.dpsite.widgets.GuessCells;
import ai.almostworking.dpsite.widgets.GuessMemo;
import ai.almostworking.dpsite.widgets.OneRoomView;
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

    private static final int[] HOUSES = {2, 7, 9, 3, 1};

    public static void main(String[] args) {
        NodeList<? extends HTMLElement> hosts = Window.current().getDocument().querySelectorAll("[data-widget]");
        for (int k = 0; k < hosts.getLength(); k++) {
            HTMLElement host = hosts.item(k);
            switch (host.getAttribute("data-widget")) {
                case "mountain" -> new MountainView(host);
                case "street" -> new StreetView(host);
                case "calls" -> new CallsView(host);
                case "reel" -> new ReelView(host, Reels.of(level(host)), false);
                case "reel-controls" -> new ReelView(host, Reels.of(level(host)), true);
                case "house-robber-reel" -> new ReelView(host, Reels.houseRobber(), true);
                case "one-room" -> new OneRoomView(host);
                case "signs-reel" -> new ReelView(host, Reels.signs(), true);
                case "dungeon-reel" -> new ReelView(host, Reels.dungeon(), true);
                case "reel-pause" -> ReelView.pauseButton(host);
                case "problem-filter" -> new ProblemFilter(host);
                case "formulas" -> new FormulaMap(host);
                case "playground" -> new Playground(host);
                case "lds-pick" -> new PickGroup(host, LESSON, PickGroup.dividing());
                case "lds-follow" -> new FollowParents(host, LESSON);
                case "lds-player" -> new Player(host, LESSON, nums -> new LargestDivisibleSubset(nums).frames(), 1, "len", "parent");
                case "lds-guess" -> new GuessCells(host, new int[] {2, 3, 4, 8, 9, 12, 27, 81});
                case "lds-check" -> new OutputChecker(host, OutputChecker.LDS_EXAMPLE, OutputCheck::check);
                case "lds-code" -> new Workshop(host, LdsCode.LESSON);
                case "lds-tree" -> new CallTree(host, CallShape.DIVISORS);
                case "hr-pick" -> new PickGroup(host, host.hasAttribute("data-nums") ? Numbers.money(host.getAttribute("data-nums")) : HOUSES, PickGroup.houses());
                case "hr-player" -> new Player(host, HOUSES, nums -> new HouseRobber(nums).frames(), Numbers::money, "Next call", -1, "dp");
                case "hr-guess" -> new GuessMemo(host, HOUSES);
                case "hr-code" -> new Workshop(host, HrCode.LESSON);
                case "hr-check" -> new OutputChecker(host, "nums: [2, 7, 9, 3, 1]\ndp: [...]\nanswer: ...", HrCheck::pasted);
                case "hr-tree" -> new CallTree(host, CallShape.HOUSES);
                case "words-code" -> new Workshop(host, WordsCode.LESSON);
                case "bag-code" -> new Workshop(host, BagCode.LESSON);
                case "path-code" -> new Workshop(host, PathCode.LESSON);
                case "sum-code" -> new Workshop(host, SumCode.LESSON);
                case "subarray-code" -> new Workshop(host, SubarrayCode.LESSON);
                case "lesson-code" -> new Workshop(host, Lessons.get(host.getAttribute("data-lesson")));
                case "make-formula" -> new FormulaBuilder(host, Lessons.get(host.getAttribute("data-lesson")).formula());
                case "formula" -> new ModelView(host, Formulas.get(host.getAttribute("data-formula")));
                case "one-step" -> new ModelView(host, Formulas.get("one-step"));
                case "max-subarray" -> new MaxSubarrayView(host, !host.hasAttribute("data-no-code"));
                case "stairs-code" -> new Workshop(host, StairsCode.LESSON);
                case "stairs-tree" -> new CallTree(host, CallShape.STAIRS);
                default -> throw new IllegalStateException("Unknown widget " + host.getAttribute("data-widget"));
            }
        }
    }

    private static int level(HTMLElement host) {
        return Integer.parseInt(host.getAttribute("data-level"));
    }
}
