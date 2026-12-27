package ai.almostworking.dpsite.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ai.almostworking.dpsite.code.Highlighter;
import org.junit.jupiter.api.Test;

class HighlighterTest {
    @Test
    void keepsEveryCharacter() {
        for (String code : new String[] {LdsCode.solvedUpTo(0), LdsCode.solvedUpTo(5), "", "\"open", "'\\", "/* open", "// end", "a\"b\\\"c\"d", "x\n\n"}) {
            StringBuilder all = new StringBuilder();
            Highlighter.split(code, (kind, text) -> all.append(text));
            assertEquals(code, all.toString());
        }
    }
}
