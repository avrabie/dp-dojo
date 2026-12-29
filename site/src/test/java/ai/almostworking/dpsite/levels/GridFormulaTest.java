package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.almostworking.dpsite.levels.GridFormula.Join;
import ai.almostworking.dpsite.levels.GridFormula.Stage;
import org.junit.jupiter.api.Test;

class GridFormulaTest {
    @Test
    void theFormulaGrowsInTheOrderOfTheStudent() {
        GridFormula g = new GridFormula();
        assertEquals("f(i, j) = ?", g.formula());
        assertTrue(g.move(2, 3).good());
        assertEquals("f(i, j) = f(i + 1, j)  ?  …", g.formula());
        assertTrue(g.move(2, 3).text().contains("already"));
        assertTrue(g.move(1, 4).good());
        assertEquals(Stage.JOIN, g.stage());
        for (Join j : Join.values()) if (j != Join.ADD) assertFalse(g.join(j).good());
        assertEquals(Stage.JOIN, g.stage());
        assertTrue(g.join(Join.ADD).good());
        assertEquals("f(i, j) = f(i + 1, j)  +  f(i, j + 1)", g.formula());
        assertNull(g.fill());
    }

    @Test
    void onlyOneMoveRightOrDownIsAMove() {
        GridFormula g = new GridFormula();
        for (int i = 0; i < GridFormula.ROWS; i++) {
            for (int j = 0; j < GridFormula.COLUMNS; j++) {
                if (!(i == 1 && j == 4) && !(i == 2 && j == 3)) assertFalse(g.move(i, j).good(), i + ", " + j);
            }
        }
        assertEquals(Stage.MOVES, g.stage());
    }

    @Test
    void wrongStopsFillTheGridToo() {
        GridFormula g = new GridFormula();
        for (int k = 0; k < 3; k++) g.showNext();
        assertEquals(Stage.STOPS, g.stage());
        g.stops(1, -1);
        assertNull(g.fill());
        assertFalse(g.stops(0, 0).good());
        assertEquals(0, g.fill()[0][0]);
        assertFalse(g.stops(1, 1).good());
        assertEquals(2, g.fill()[2][5], "the message talks about this cell");
        assertFalse(g.stops(0, 1).good());
        assertTrue(g.stops(1, 0).good());
        assertEquals(GridFormula.WALKS, g.fill()[0][0]);
        assertEquals(3, g.fill()[1][4], "the numbers of the second question");
        assertEquals(1, g.fill()[2][3]);
        assertEquals(Stage.DONE, g.stage());
    }
}
