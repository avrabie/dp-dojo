package ai.almostworking.dpsite.player;

import ai.almostworking.dpsite.draw.Scene;

/**
 * One recorded step.
 *
 * @param line     which line of the code on the page is running (its data-line)
 * @param message  what happens, in plain words. `Parts like this` are shown as code
 * @param chapter  true for the first step of a new number or a new phase
 */
public record Frame(String line, String message, boolean chapter, Scene scene) { }
