package ai.almostworking.dpsite.code;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** Compiles and runs Java in the browser. The work happens in java-runner.js and its two workers. */
public final class JavaRunner {
    @JSFunctor
    public interface OnText extends JSObject {
        void accept(String text);
    }

    @JSFunctor
    public interface OnError extends JSObject {
        void accept(String file, int line, int column, String message);
    }

    @JSFunctor
    public interface OnOutput extends JSObject {
        void accept(String how, String output);
    }

    private JavaRunner() { }

    /** False when the page was opened from a file, because the browser then refuses to load the compiler. */
    @JSBody(script = "return location.protocol !== 'file:' && typeof Worker === 'function' && typeof DecompressionStream === 'function' && !!window.runJava;")
    public static native boolean isAvailable();

    @JSBody(script = "return location.protocol === 'file:';")
    public static native boolean isOpenedFromFile();

    @JSBody(params = {"name1", "text1", "name2", "text2", "main", "timeLimit", "onStatus", "onError", "onOutput", "onFailure"},
            script = "window.runJava(name1, text1, name2, text2, main, timeLimit, onStatus, onError, onOutput, onFailure);")
    public static native void run(String name1, String text1, String name2, String text2, String main, int timeLimit,
            OnText onStatus, OnError onError, OnOutput onOutput, OnText onFailure);
}
