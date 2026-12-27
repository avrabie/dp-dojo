# Dynamic programming in Java

Learn dynamic programming one level at a time, from Fibonacci to bitmask DP, with small Java programs and an interactive site.

**Try it: [dp.s4v3.net](https://dp.s4v3.net)**

On the site you can step through an algorithm picture by picture, guess the next value, and write and run Java in the browser. Every level has a page with an animation and the text of the guide. A list of all problems, by level, shows which ones have a lesson. Level 5 also has a full interactive lesson, Largest Divisible Subset, and lessons for the other levels are still to come.

## What is where

| Folder | What it holds |
| --- | --- |
| [dp-course/](dp-course/README.md) | The course: a guide to all 10 levels, step-by-step lessons, and a Java solution for each level |
| [site/](site/README.md) | The interactive site, written in Java and turned into JavaScript by [TeaVM](https://teavm.org) |
| [dojo/dp-dojo/](dojo/dp-dojo) | Practice solutions, as a Gradle project |
| [master-dp.md](master-dp.md) and [research/](research) | Notes on the five core patterns |
| [k8s/](k8s/README.md) | How the site is published to dp.s4v3.net |

## Start here

- To learn, read the [guide](dp-course/guide.md) or open the [site](https://dp.s4v3.net).
- To check the course solutions against a brute-force search:

  ```bash
  cd dp-course/java && javac *.java && java Check
  ```

- To build the site into `site/dist/`:

  ```bash
  cd site && ./gradlew site
  ```
