import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * A small grep-like tool that prints the lines of a file containing a pattern.
 *
 * <pre>
 * Usage: search [options] &lt;pattern&gt; &lt;file&gt;
 *
 * Options:
 *   -i   ignore case when matching
 *   -n   prefix each printed line with its line number
 *   -v   invert match: print lines that do NOT contain the pattern
 *   -c   print only the number of matching lines
 *   -w   match the pattern only as a whole word
 * </pre>
 *
 * The pattern is matched as a literal string (not a regular expression).
 *
 * Exit status (same as grep): 0 if at least one line matched, 1 if no line
 * matched, 2 on usage or I/O error.
 */
public class Search {

    static final int EXIT_MATCH = 0;
    static final int EXIT_NO_MATCH = 1;
    static final int EXIT_ERROR = 2;

    private static final String USAGE = "Usage: search [-i] [-n] [-v] [-c] [-w] <pattern> <file>";

    private final boolean ignoreCase;
    private final boolean lineNumbers;
    private final boolean invert;
    private final boolean countOnly;
    private final boolean wholeWord;
    private final String pattern;

    Search(String pattern, boolean ignoreCase, boolean lineNumbers,
           boolean invert, boolean countOnly, boolean wholeWord) {
        this.ignoreCase = ignoreCase;
        this.lineNumbers = lineNumbers;
        this.invert = invert;
        this.countOnly = countOnly;
        this.wholeWord = wholeWord;
        this.pattern = ignoreCase ? pattern.toLowerCase(Locale.ROOT) : pattern;
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }

    /** Parses the arguments, runs the search and returns the exit status. */
    static int run(String[] args) {
        boolean ignoreCase = false;
        boolean lineNumbers = false;
        boolean invert = false;
        boolean countOnly = false;
        boolean wholeWord = false;

        int i = 0;
        while (i < args.length && args[i].startsWith("-") && args[i].length() > 1) {
            String arg = args[i];
            if (arg.equals("--")) {
                i++;
                break;
            }
            // Allow combined flags such as -in.
            for (char flag : arg.substring(1).toCharArray()) {
                switch (flag) {
                    case 'i' -> ignoreCase = true;
                    case 'n' -> lineNumbers = true;
                    case 'v' -> invert = true;
                    case 'c' -> countOnly = true;
                    case 'w' -> wholeWord = true;
                    default -> {
                        System.err.println("search: unknown option -" + flag);
                        System.err.println(USAGE);
                        return EXIT_ERROR;
                    }
                }
            }
            i++;
        }

        if (args.length - i != 2) {
            System.err.println(USAGE);
            return EXIT_ERROR;
        }

        String pattern = args[i];
        Path file = Path.of(args[i + 1]);
        if (pattern.isEmpty()) {
            System.err.println("search: pattern must not be empty");
            return EXIT_ERROR;
        }

        Search search = new Search(pattern, ignoreCase, lineNumbers, invert, countOnly, wholeWord);
        try {
            int matches = search.searchFile(file);
            return matches > 0 ? EXIT_MATCH : EXIT_NO_MATCH;
        } catch (NoSuchFileException e) {
            System.err.println("search: " + file + ": No such file");
            return EXIT_ERROR;
        } catch (IOException e) {
            System.err.println("search: " + file + ": " + e.getMessage());
            return EXIT_ERROR;
        }
    }

    /** Prints matching lines (or their count) and returns the number of matches. */
    int searchFile(Path file) throws IOException {
        int count = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (matches(line) != invert) {
                    count++;
                    if (!countOnly) {
                        System.out.println(lineNumbers ? lineNumber + ":" + line : line);
                    }
                }
            }
        }
        if (countOnly) {
            System.out.println(count);
        }
        return count;
    }

    /** Returns true if the line contains the pattern, honouring -i and -w. */
    boolean matches(String line) {
        String text = ignoreCase ? line.toLowerCase(Locale.ROOT) : line;
        int from = 0;
        int index;
        while ((index = text.indexOf(pattern, from)) >= 0) {
            if (!wholeWord || isWholeWord(text, index, pattern.length())) {
                return true;
            }
            from = index + 1;
        }
        return false;
    }

    private static boolean isWholeWord(String text, int start, int length) {
        int end = start + length;
        boolean startOk = start == 0 || !isWordChar(text.charAt(start - 1));
        boolean endOk = end == text.length() || !isWordChar(text.charAt(end));
        return startOk && endOk;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }
}
