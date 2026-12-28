package ai.almostworking.dpsite.code;

/** Adds a plain explanation to the compiler errors that beginners see most. */
public final class JavacErrors {
    private JavacErrors() { }

    public static String explain(String message) {
        String m = message.toLowerCase();
        if (m.contains("';' expected")) return "A semicolon is missing at the end of a statement.";
        if (m.contains("reached end of file")) return "A closing `}` is missing. Every `{` needs one.";
        if (m.contains("class, interface, enum, or record expected")) return "There is probably one `}` too many above this line.";
        if (m.contains("')' expected") || m.contains("')' or ',' expected")) return "A closing `)` is missing, or something before it is.";
        if (m.contains("missing return statement")) return "This method promises a result, so every path through it must `return` one.";
        if (m.contains("cannot find symbol") && m.contains("class scanner")) return "There is no `Scanner` here, because the program can't read input. Put the values in your code.";
        if (m.contains("cannot find symbol")) return "Java doesn't know this name. Check the spelling, capital letters, and that it is declared inside the same `{ }`.";
        if (m.contains("might not have been initialized")) return "Give the variable a first value where you declare it.";
        if (m.contains("already defined")) return "This name is used twice in the same method. Remove the type to reuse the variable, or choose another name.";
        if (m.contains("cannot be converted to boolean")) return "An `if` needs a yes or no question. Compare with `==`, not `=`.";
        if (m.contains("incompatible types")) return "The value has a different type than the place you put it in.";
        if (m.contains("unreachable statement")) return "Java can never reach this line, because the code before it always leaves or loops.";
        if (m.contains("not a statement")) return "This line doesn't do anything yet. Did you mean to store a value with `=`?";
        return "";
    }
}
