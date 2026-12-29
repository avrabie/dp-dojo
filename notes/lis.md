Longest Increasing Subsequence
// the answer is the largest f(a, i), over every i
int f(int[] a, int i) {
int best = 0;
for (int j = i + 1; j < a.length; j++)
if (a[j] > a[i]) best = Math.max(best, f(a, j));
return 1 + best;
}

this is not quite the way i solved it, although this is correct. Although this is kinda cool how you did it.
