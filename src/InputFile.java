import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/** Reads and checks an input file: number of frames, tick interval T, reference string. */
public class InputFile {
    static final int MAX_FRAMES = 20;
    static final int MAX_TICK = 1000;
    static final int MAX_PAGE = 99;
    static final int MAX_REFERENCES = 1000;

    final int frames;
    final int tick;
    final Reference[] references;

    private InputFile(int frames, int tick, Reference[] references) {
        this.frames = frames;
        this.tick = tick;
        this.references = references;
    }

    static InputFile read(String fileName) throws InputException {
        List<String[]> lines = readLines(fileName);
        if (lines.isEmpty()) {
            throw new InputException("the input file is empty");
        }
        int frames = parseSingle(lines.get(0), "number of frames", 1, MAX_FRAMES);
        if (lines.size() < 2) {
            throw new InputException("the tick interval T is missing");
        }
        int tick = parseSingle(lines.get(1), "tick interval T", 1, MAX_TICK);

        List<Reference> refs = new ArrayList<Reference>();
        for (int i = 2; i < lines.size(); i++) {
            for (String token : lines.get(i)) {
                refs.add(parseReference(token));
            }
        }
        if (refs.isEmpty()) {
            throw new InputException("the reference string is missing");
        }
        if (refs.size() > MAX_REFERENCES) {
            throw new InputException("too many references: " + refs.size()
                    + " (at most " + MAX_REFERENCES + ")");
        }
        return new InputFile(frames, tick, refs.toArray(new Reference[0]));
    }

    /** Returns the non-blank lines, each one split at spaces and tabs. */
    private static List<String[]> readLines(String fileName) throws InputException {
        List<String[]> lines = new ArrayList<String[]>();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "UTF-8"))) {
            String line;
            boolean first = true;
            while ((line = in.readLine()) != null) {
                if (first && line.startsWith("\uFEFF")) {
                    line = line.substring(1);   // byte order mark written by some editors
                }
                first = false;
                line = line.replaceAll("^[ \t]+|[ \t]+$", "");
                if (!line.isEmpty()) {
                    lines.add(line.split("[ \t]+"));
                }
            }
        } catch (IOException e) {
            throw new InputException("cannot read the file '" + fileName + "'");
        }
        return lines;
    }

    private static int parseSingle(String[] tokens, String what, int min, int max)
            throws InputException {
        if (tokens.length != 1) {
            throw new InputException("the line with the " + what + " must contain one integer");
        }
        return parseInteger(tokens[0], what, min, max);
    }

    /** Parses an integer written with digits only and checks its range. */
    static int parseInteger(String text, String what, int min, int max) throws InputException {
        if (!text.matches("-?[0-9]+")) {
            throw new InputException(what + " is not an integer: '" + text + "'");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {     // too large for an int
            value = -1;
        }
        if (value < min || value > max) {
            throw new InputException(what + " must be from " + min + " to " + max + ": " + text);
        }
        return value;
    }

    private static Reference parseReference(String token) throws InputException {
        if (!token.matches("[0-9]+w?")) {
            throw new InputException("invalid reference: '" + token + "'");
        }
        boolean write = token.endsWith("w");
        String number = write ? token.substring(0, token.length() - 1) : token;
        return new Reference(token, parseInteger(number, "page number", 0, MAX_PAGE), write);
    }
}
