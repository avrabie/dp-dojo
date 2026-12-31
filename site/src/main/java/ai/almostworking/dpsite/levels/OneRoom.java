package ai.almostworking.dpsite.levels;

import ai.almostworking.dpsite.levels.FormulaMaker.Reply;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The start of the Dungeon Game lesson: a dungeon with only one room, where the princess already is. The student finds
 * the health for a room that takes some and for a room that gives some, and then one formula for both.
 */
public final class OneRoom {
    static final int TAKES = -5;
    static final int GIVES = 3;

    /** A formula to choose. The page shows the label, and the tests work out the value. */
    public record Choice(String label, IntUnaryOperator value, String reply) { }

    public static final List<Choice> CHOICES = List.of(
            new Choice("1 + room", room -> 1 + room, "For -5 that gives 1 + (-5) = -4. But a room that takes health needs more at the door, not less."),
            new Choice("1 - room", room -> 1 - room, "For -5 that gives 1 - (-5) = 6, and that is right. But for 3 it gives 1 - 3 = -2. Can a knight with -2 health walk in?"),
            new Choice("max(1, room)", room -> Math.max(1, room), "For -5 that gives 1. The knight enters with 1, and the room takes 5. That is a short visit."),
            new Choice("max(1, 1 - room)", room -> Math.max(1, 1 - room), "For -5: 1 - (-5) = 6. For 3: 1 - 3 = -2, but you need at least 1. One formula, and both rooms are right."),
            new Choice("min(1, 1 - room)", room -> Math.min(1, 1 - room), "For -5 that gives 1, and for 3 it gives -2. Both are too small."));

    private int solved;

    /** 0 and 1 ask for a number, 2 asks for the formula, and 3 is the end. */
    public int solved() {
        return solved;
    }

    /** The number in the room that the student sees. */
    public String room() {
        return solved == 0 ? "" + TAKES : solved == 1 ? "" + GIVES : "room";
    }

    public String question() {
        return switch (solved) {
            case 0 -> "This dungeon has only one room, and the princess is already there. The room says -5, so it takes 5 health. What is the smallest health that the knight needs at the door?";
            case 1 -> "Again only one room with the princess. But now the room says 3, so it gives 3 health. What is the smallest health that the knight needs at the door?";
            case 2 -> "Now make one formula for every room. `room` is the number in it. Which formula is right for -5 and also for 3?";
            default -> "You can solve every dungeon with one room. In a bigger dungeon, the princess’s room is still the last one. So keep this formula. You will need it.";
        };
    }

    /** What the student knows so far, one line for each room. */
    public List<String> known() {
        return List.of("room = -5:  " + (solved > 0 ? "6" : "?"), "room = 3:   " + (solved > 1 ? "1" : "?"), "every room: " + (solved > 2 ? "max(1, 1 - room)" : "?"));
    }

    public Reply number(int health) {
        int room = solved == 0 ? TAKES : GIVES;
        int left = health + room;
        if (health < 1) {
            return new Reply(false, (left == 1 ? "You worked it out well: " + health + " + 3 = 1. But a" : "A") + " knight with " + health + " health is dead at the door, before the room can help.");
        }
        if (left < 1) return new Reply(false, "The knight enters with " + health + ", and the room takes 5. " + health + " - 5 = " + left + ". At 0 or less the knight is dead.");
        if (health > Math.max(1, 1 - room)) return new Reply(false, "With " + health + " the knight lives, and " + left + " is left. But is there a smaller number that is enough?");
        solved++;
        return new Reply(true, room == TAKES ? "Yes. 6 - 5 = 1, and 1 health is just enough to be alive." : "Yes. The knight must be alive at the door, and that needs 1. After the room it is 1 + 3 = 4. More than needed, but nobody complains.");
    }

    public Reply choose(Choice c) {
        boolean good = c.label().equals("max(1, 1 - room)");
        if (good) solved = 3;
        return new Reply(good, c.reply());
    }

    public Reply showNext() {
        return solved == 0 ? number(6) : solved == 1 ? number(1) : choose(CHOICES.get(3));
    }

    public void restart() {
        solved = 0;
    }
}
