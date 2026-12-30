package ai.almostworking.dpdojo.dp.level2;

import static org.junit.jupiter.api.Assertions.*;

class MaximumSquareFillTest {

    @org.junit.jupiter.api.Test
    void maximalSquare() {
        char[][] matrix = {
                {'1', '0', '1', '0', '0'},
                {'1', '0', '1', '1', '1'},
                {'1', '1', '1', '1', '1'},
                {'1', '0', '0', '1', '0'}
        };
        assertEquals(4, new MaximumSquareFill().maximalSquare(matrix));
    }

}