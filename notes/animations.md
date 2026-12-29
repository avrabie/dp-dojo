OK, the animation for int f(int[] a, int i) {
if (i == a.length) return 0;
return a[i] + f(a, i + 1);
}
in the formulas

it animates from end to start. This is correct, but from the code this is not intuitive.
why: let's examine return a[i] + f(a, i + 1);
we first put the value a[i] + then we add and then we should put a pointer to another vlaue which is a function, which gets evaluated. I would like the animation to go from start with pointers to finish, and then from finish, where we get the stop conditions back to the first one. I think this will be more intuitive for the students. 