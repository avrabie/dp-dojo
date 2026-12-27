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

`dist/` is made by the build, so change the files in `src/` instead. To publish the site, upload what is inside `dist/`.

## What is where

| Folder | What it holds |
| --- | --- |
| `src/main/web/` | The pages, the style, the fonts, and the files students download |
| `src/main/web/java/` | The Java compiler that runs in the browser. `NOTICE.txt` says where it comes from and how to build it. Keep that file online, because it holds the licence information |
| `src/main/web/java-runner.js` | Compiles and runs a student's program, and stops it after 2 seconds |
| `.../code/` | The Java side of the runner, the colours in the editor, and plain words for compiler errors |
| `.../levels/` | One class per lesson: the solution, recording a picture at every step |
| `.../player/` | Back, Next, Play, the timeline, and reading the student's numbers |
| `.../draw/` | The arrays and the arrows |
| `.../widgets/` | The puzzles, the guessing game, the editor, the output checker and the call tree |
| `.../Main.java` | Connects each `data-widget` in a page to its Java class |

## Add a lesson

1. Write the solution in `levels/`, and call `record(...)` wherever something interesting happens.
2. Copy a page in `src/main/web/` and give each line of the code listing a `data-line` name. `record` uses the same names.
3. Add the new widgets to `Main.java`, and link the page from `index.html`.
