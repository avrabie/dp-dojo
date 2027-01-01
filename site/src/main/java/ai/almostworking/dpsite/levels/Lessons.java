package ai.almostworking.dpsite.levels;

import java.util.List;

/** The lessons that are written as a Recipe. A page shows one with data-widget="lesson-code" data-lesson="its key". */
public final class Lessons {
    public static final List<Recipe> ALL = List.of(
            DeleteAndEarnRecipe.LESSON,
            DecodeWaysRecipe.LESSON,
            UniquePathsRecipe.LESSON,
            UniquePathsIIRecipe.LESSON,
            MaximalSquareGrowRecipe.LESSON,
            MaximalSquareRecipe.LESSON,
            LongestIncreasingSubsequenceRecipe.LESSON,
            NumberOfLongestIncreasingSubsequenceRecipe.LESSON,
            RussianDollEnvelopesRecipe.LESSON,
            DungeonGameRecipe.LESSON,
            PartitionEqualSubsetSumRecipe.LESSON,
            TargetSumRecipe.LESSON,
            LongestPalindromicSubsequenceRecipe.LESSON,
            CoinChangeRecipe.LESSON,
            CoinChangeBottomUpRecipe.LESSON
    );

    private Lessons() { }

    public static Recipe get(String key) {
        for (Recipe r : ALL) if (r.key().equals(key)) return r;
        throw new IllegalArgumentException("No lesson " + key);
    }
}
