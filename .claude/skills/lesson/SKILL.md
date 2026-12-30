---
name: lesson
description: Turn a solved DP problem from dojo/ into a lesson on the site in site/. Use when asked to make, create or build a lesson from a solution, such as "/lesson UniquePaths".
argument-hint: <class name of the solution, such as UniquePaths>
context: fork
---
Make a site lesson from the solution: $ARGUMENTS

A lesson is two new files, one line in `Lessons.java`, and small edits to the formula map or the guide when they apply. Everything else (Run, the check, the memo messages, the tests) is shared code. **Read only the files named here.** You don't need the other lessons, `*Code.java`, `*Check.java`, `Recipe.java`, `RecipeTest.java` or the widgets.

## 1. Read

- The solution: `find dojo -name '<Name>.java'`. It is Adrian's own code: never change it. Keep their method names, parameter order, and order of calls in the lesson.
- `grep -n "<Problem title>" dp-course/guide.md site/src/main/java/ai/almostworking/dpsite/formulas/*.java`. The guide says the level. The formula map may already have the formula (`add("<id>", ...`) and so an animation.
- The model lesson: `site/src/main/java/ai/almostworking/dpsite/levels/UniquePathsRecipe.java` and `site/src/pages/problems/unique-paths.html`. Copy their shape, not their sentences.

First check that the solution is right, by hand or with a few brute-force cases. If it is wrong or slow, teach the correct version and say so in your report. Look closely at the mark for "not solved yet": can it also be a real answer?

## 2. Write `site/src/main/java/ai/almostworking/dpsite/levels/<Name>Recipe.java`

Copy the shape of `UniquePathsRecipe.java`:

- **`formula(new FormulaMaker(rows, columns)...)` is the heart of the lesson.** The student makes the recurrence by clicking, before any code: What are the possibilities? How do their answers come together? When do we stop?
  - `board` is what stands on the places from the start. `at` is where the student stands, near enough to the end that the known answers are small. `possibility(row, column, mark, known, term, reply)` is a place that `f` asks next. The term can include a price: `nums[i] + f(i + 2)`. For one index, use one row.
  - `otherwise` explains every other place. `wrongJoin` explains every tempting way to combine, with the known numbers ("That gives 3. But then you forget ..."). `join` has a `#` for every term: `"#  +  #"`, `"max(#, #)"`.
  - `stop(label, name, answer, choices...)`, two at most. `fills` works out the whole board with the student's stops, also wrong ones, and `wrongStops` asks about what looks odd there. Don't give the answer away.
  - The first place of the board must say the answer of the example. When the answer comes from another place, or `f` isn't the answer itself (a side, not an area), give what the first place says: `first(1)`. A search over all places is then a step of its own, between the stops and the memo, as in `MaximalSquareRecipe.java`.
  - It fits when the possibilities are places on a row or a table. If they aren't (a different number of calls each time, two functions), leave it out, ask the three questions in the text, and say so in the report.
- `trust(0, call, answer, hint, known call, known answer, ...)`: Run checks step 0 without any stop, by answering the smaller calls. Choose known answers for which max, min and plus differ.
- `todo1|` lines show until step 1 is solved, `done1|` lines from then on, `done1 todo2|` in between. Marks start at the column of `class`.
- Every step k needs a comment `TODO step k` in the starter, and none may be left at the end.
- The steps are always: 0 the formula, 1 the stops, last the memo. The memo step must be the last one.
- Every step before the memo needs a check of its own, with the shown example, so that Run finds the first wrong step: `trust` for the formula, and a `probe` for every stop: `probe(step, call, answer, "On the goal", hint)`. Write the call without the memo, also when `f` has one later. The unsolved starter must fail `trust`, so its "for now" value must not be the right answer.
- `solves(call, answer)`: the example of the page first, then small and odd cases. `otherwise(hint)` is for wrong answers that no mistake explains. `before(k, praise)` is shown when step k is next.
- `memo(fresh, call)`: an empty memo for the example of the page, and the first call of `f` without the memo.
- `mistake(step, from, to, sign, why)`: three to six real mistakes, first any that Adrian mentioned, then likely ones. The test replaces every `from` by `to` in the solved program (without the memo for earlier steps), runs it and expects this `why`. `sign` is a regular expression on the code **without spaces and comments**. The first sign that matches wins, so put special ones first. Mistakes with the memo (no fill, read before the stops, never stored, never read) are already explained by Recipe.
- `large(call, answer, about, hint)` must need over a billion calls without the memo (count them with a short script), and its answer must fit in an int. If a real answer can equal the usual mark, add a second `large` that shows it, with its `why`.

Then add `<Name>Recipe.LESSON` to the list in `Lessons.java`.

## 3. Write `site/src/pages/problems/<key>.html`

Copy the shape of `unique-paths.html`: the lines at the top (`level` is the guide's level), the lead, and the sections `idea` (the example and its answer, nothing more), `formula`, `watch`, `write` and `next`. The widgets are `data-widget="make-formula" data-lesson="<key>"`, `data-widget="formula" data-formula="<id in the map>"` and `data-widget="lesson-code" data-lesson="<key>"`.

RecipeTest checks every click of the formula part. It also checks the page: one `data-step` per step, numbered from 0. The last hint of a step is its code, with lines exactly as in the program. No line of the solution stands outside the hints.

`title` and `leetcode` connect the page to the guide. If the guide doesn't list the problem, add a row to its level's table. `picture` is a row of numbers for the start page, a star marks a cell. For a row of numbers use `<div class="things row" role="img" aria-label="..."><i><span>2</span></i><b><span>4</span></b></div>`, and for a grid `.prices` as in the model (`b` is chosen). Leave the `watch` section out when the map has no such formula, and say so in the report. When the animation uses another example or order than the lesson, say so on the page. Don't change the animation.

If the formula map lists the problem as `p(198, "House Robber", ...)`, change that to `lesson("198", "House Robber", <same slug and note>, "<key>")`, so the map links to the lesson.

## How Adrian wants a lesson

- **Build the intuition in this order: the possibilities, how they come together (that is the recurrence formula), the stops, the memo.** The student finds each one. It is not a silver bullet for every DP problem, so don't promise that.
- As short as possible. First state the problem. A small funny story is welcome, in one or two sentences.
- Think recursively and **forward**: `f(i)` is the answer from `i` to the end. A bigger problem is solved with smaller ones until a stop. State every stop explicitly.
- **No solution code outside the hints**, and no formula that gives it away. Ask questions instead.
- Plain recursion first, without a word about the memo. The memo is only an optimization, in the last step.
- A few concrete numbers, worked out by hand. Simple English, short sentences, for beginners. No em-dashes.
- When their code took a detour or a trap, that is the best material: show the trap, not the fix.

## 4. Check

```bash
cd site && ./gradlew test --tests '*RecipeTest' --tests '*FormulasTest'   # seconds; repeat until it passes
./gradlew test site                                                      # once, at the end: builds dist/
```

RecipeTest compiles and runs every step and every mistake, and checks that the page and the code agree. After a failure, fix and run only the first command. No test reads the text: work out every number in it with a script or by hand, and look at the page once if you have a browser. Java 21 or newer is needed.

Do not commit, push or deploy. Adrian looks at `site/dist` first.

## 5. Report

In a few lines: the page's address (`problems/<key>.html`), what you taught differently from their solution and why, what you left out, and `jwebserver -p 8000 -d site/dist` to see it.
