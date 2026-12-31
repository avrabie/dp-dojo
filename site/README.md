# The DP site

An interactive site that teaches dynamic programming in Java, one level at a time. The algorithms and the pictures are written in Java. [TeaVM](https://teavm.org) turns them into JavaScript.

## See it

```bash
jwebserver -p 8000 -d "$PWD/dist"    # comes with Java 18 and later
```

Then open http://localhost:8000. You can also open `dist/index.html` as a file. Everything works that way except the Run button, because browsers load the Java compiler only from a web address.

## Change it

```bash
./gradlew test    # checks the algorithm and the output checker
./gradlew site    # builds everything into dist/
```

`dist/` is made by the build, so change the files in `src/` instead. The levels and the list of problems come from `../dp-course/guide.md`, so a change there reaches the site with the next build. To publish the site, upload what is inside `dist/`.

## What is where

| Folder | What it holds |
| --- | --- |
| `src/pages/problems/` | The lessons, one file per problem |
| `src/pages/templates/` | The start page and the other pages, with places like `{{levels}}` to fill in |
| `src/main/web/` | The styles, the fonts, and the files students download |
| `src/pages/java/` | A small Java program that makes all pages from the guide, the lessons and the templates |
| `src/main/web/java/` | The Java compiler that runs in the browser. `NOTICE.txt` says where it comes from and how to build it. Keep that file online, because it holds the licence information |
| `src/main/web/java-runner.js` | Compiles and runs a student's program, and stops it when it runs too long |
| `.../code/` | The Java side of the runner, the colours in the editor, and plain words for compiler errors |
| `.../home/` | The mountain and the tree of calls on the start page |
| `.../reels/` | The ten small animations. `Reels.java` runs the algorithm of each level and records what to show |
| `.../formulas/` | The map of formulas. `Formulas.java` holds every formula with its example, its Java code and its problems |
| `.../levels/` | One class per lesson: the solution, recording a picture at every step |
| `.../player/` | Back, Next, Play, the timeline, and reading the student's numbers |
| `.../draw/` | The arrays and the arrows |
| `.../widgets/` | The puzzles, the guessing game, the editor, the output checker and the call tree |
| `.../Main.java` | Connects each `data-widget` in a page to its Java class |

## The addresses

| Address | Page |
| --- | --- |
| `index.html` | The start page |
| `problems.html` | All problems by level, with search. `problems.html#level-5` goes to one level |
| `levels/level-5.html` | A level: the animation, the text of the guide, and its problems |
| `problems/largest-divisible-subset.html` | The lesson for one problem |
| `practice.html` | An editor for any Java program, with its output next to it |
| `formulas.html` | One formula in the middle, and the changes that lead to the others. `formulas.html#knapsack` opens one. |
| `how-it-works.html` | The five questions, and memo or table |

`level05-largest-divisible-subset.html` was the first address of the first lesson. It sends visitors to the new one.

## Add a lesson

The short way: in Claude Code, type `/lesson UniquePaths` with the class name of a solution in `dojo/`. The skill is in `.claude/skills/lesson/`. It writes the lesson as a `Recipe`, which needs one Java file and one page. `RecipeTest` checks every recipe.

By hand, for a lesson with its own pictures:

1. Write the solution in `levels/`, and call `record(...)` wherever something interesting happens.
2. Copy a file in `src/pages/problems/` and name it after the problem. Give each line of the code listing a `data-line` name. `record` uses the same names.
3. Fill in the lines at the top of the file:

   ```
   ---
   title: Largest Divisible Subset
   level: 5
   leetcode: 368
   summary: One sentence for the lists.
   picture: 1* 2* 3 4* 8* 9
   ---
   ```

   `leetcode` connects the lesson to the problem in the guide. Leave it out for a classic problem, and use the same title as the guide. `order` is optional: `order: 1` puts a lesson first in its level. Lessons without it count as 100. Level 2 goes from easiest to most difficult, with Dungeon Game (`order: 104`) last, and its table in the guide says what is new compared with the problem before. So give a new lesson there an `order` too, and check the text of the next one. `change` is optional: on the page of the level, it says what is new in the main example. `picture` is optional too: it draws a row of cells on the start page, and a star marks a cell.
4. Add the new widgets to `Main.java`.

The build then links the lesson from the start page, the page of its level and the list of problems.

The build also ends the lesson with a link to its formula on the map, so don't write that link yourself. It comes from the line `lesson(...)` in `Formulas.java`. When the note there begins with "Exactly this formula" or "This formula", the link says "this formula". With any other note, it names the formula and says that the map tells what is different in this problem. A lesson without such a line gets no link. If the text of a lesson already links to its formula, as in Sum of an Array, the build adds no second link.
