package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OneRoomTest {
    /** Tries every health, without a formula. */
    private static int smallest(int room) {
        int health = 1;
        while (health + room < 1) health++;
        return health;
    }

    @Test
    void onlyTheSmallestHealthIsRight() {
        for (int stage = 0; stage < 2; stage++) {
            int right = smallest(stage == 0 ? OneRoom.TAKES : OneRoom.GIVES);
            for (int health = -10; health <= 20; health++) {
                OneRoom room = new OneRoom();
                for (int k = 0; k < stage; k++) room.showNext();
                FormulaMaker.Reply r = room.number(health);
                assertEquals(health == right, r.good(), stage + " " + health);
                assertEquals(stage + (r.good() ? 1 : 0), room.solved());
                assertFalse(r.text().isBlank());
            }
        }
    }

    @Test
    void onlyOneFormulaIsRight() {
        for (OneRoom.Choice c : OneRoom.CHOICES) {
            OneRoom room = new OneRoom();
            room.showNext();
            room.showNext();
            boolean both = c.value().applyAsInt(OneRoom.TAKES) == smallest(OneRoom.TAKES) && c.value().applyAsInt(OneRoom.GIVES) == smallest(OneRoom.GIVES);
            assertEquals(both, room.choose(c).good(), c.label());
            if (both) for (int x = -20; x <= 20; x++) assertEquals(smallest(x), c.value().applyAsInt(x), c.label() + " " + x);
        }
    }

    @Test
    void showMeGoesToTheEnd() {
        OneRoom room = new OneRoom();
        for (int k = 0; k < 3; k++) assertTrue(room.showNext().good());
        assertEquals(3, room.solved());
        assertFalse(String.join("", room.known()).contains("?"));
        room.restart();
        assertEquals("-5", room.room());
    }
}
