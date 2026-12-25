/**
 * CENG 305 - Page Replacement Simulator.
 *
 *   java PageSim input.txt                     traces of all algorithms
 *   java PageSim input.txt --sweep MIN MAX     tables for MIN to MAX frames
 */
public class PageSim {
    static final String[] NAMES = {"FIFO", "LRU", "OPT", "CLOCK", "AGING"};

    public static void main(String[] args) {
        try {
            System.out.print(run(args));
            System.out.flush();
        } catch (InputException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    /** Checks the command line, reads the file and returns the complete output. */
    private static String run(String[] args) throws InputException {
        if (args.length == 0) {
            throw new InputException(
                    "no input file; usage: java PageSim input.txt [--sweep MIN MAX]");
        }
        if (args[0].startsWith("--")) {
            throw new InputException("the first argument must be the input file: " + args[0]);
        }
        if (args.length == 1) {
            return traces(InputFile.read(args[0]));
        }
        if (!args[1].equals("--sweep")) {
            throw new InputException("unknown option: " + args[1]);
        }
        if (args.length != 4) {
            throw new InputException("--sweep needs exactly two numbers, MIN and MAX");
        }
        int min = InputFile.parseInteger(args[2], "MIN", 1, InputFile.MAX_FRAMES);
        int max = InputFile.parseInteger(args[3], "MAX", 1, InputFile.MAX_FRAMES);
        if (min > max) {
            throw new InputException("MIN (" + min + ") is larger than MAX (" + max + ")");
        }
        return sweep(InputFile.read(args[0]), min, max);
    }

    /** Creates the five algorithms in the order of NAMES, all with empty frames. */
    private static Algorithm[] createAll(int frames, InputFile input) {
        return new Algorithm[] {
            new Fifo(frames),
            new Lru(frames),
            new Opt(frames, input.references),
            new Clock(frames),
            new Aging(frames, input.tick)
        };
    }

    // ---------------------------------------------------------------- normal mode

    private static String traces(InputFile input) {
        StringBuilder out = new StringBuilder();
        Algorithm[] algorithms = createAll(input.frames, input);
        for (int a = 0; a < algorithms.length; a++) {
            if (a > 0) {
                out.append('\n');
            }
            out.append(NAMES[a]).append(", ").append(input.frames).append(" frames");
            if (algorithms[a] instanceof Aging) {
                out.append(", T = ").append(input.tick);
            }
            out.append('\n');
            trace(algorithms[a], input.references, out);
        }
        return out.toString();
    }

    private static void trace(Algorithm algorithm, Reference[] references, StringBuilder out) {
        out.append(" Ref |");
        for (int f = 0; f < algorithm.pages.length; f++) {
            out.append(right("F" + f, 3)).append(' ');
        }
        out.append(" | Fault\n");

        for (int i = 0; i < references.length; i++) {
            String result = algorithm.access(references[i], i + 1);
            out.append(right(references[i].text, 4)).append(" |");
            for (int f = 0; f < algorithm.pages.length; f++) {
                int page = algorithm.pages[f];
                out.append(right(page == Algorithm.EMPTY ? "-" : String.valueOf(page), 3));
                out.append(algorithm.modified[f] ? '*' : ' ');
            }
            out.append(" | ").append(result).append('\n');
        }
        out.append("Page faults: ").append(algorithm.pageFaults);
        out.append(", write-backs: ").append(algorithm.writeBacks).append('\n');
    }

    // ----------------------------------------------------------------- sweep mode

    private static String sweep(InputFile input, int min, int max) {
        StringBuilder faults = tableStart("Page faults");
        StringBuilder writes = tableStart("Write-backs");
        for (int frames = min; frames <= max; frames++) {
            faults.append(right(String.valueOf(frames), 6));
            writes.append(right(String.valueOf(frames), 6));
            for (Algorithm algorithm : createAll(frames, input)) {
                for (int i = 0; i < input.references.length; i++) {
                    algorithm.access(input.references[i], i + 1);
                }
                faults.append(" | ").append(right(String.valueOf(algorithm.pageFaults), 5));
                writes.append(" | ").append(right(String.valueOf(algorithm.writeBacks), 5));
            }
            faults.append('\n');
            writes.append('\n');
        }
        return faults.append('\n').append(writes).toString();
    }

    private static StringBuilder tableStart(String title) {
        StringBuilder table = new StringBuilder(title).append("\nFrames");
        for (String name : NAMES) {
            table.append(" | ").append(right(name, 5));
        }
        return table.append('\n');
    }

    /** Adds spaces on the left until the text has the given width. */
    private static String right(String text, int width) {
        StringBuilder s = new StringBuilder();
        for (int i = text.length(); i < width; i++) {
            s.append(' ');
        }
        return s.append(text).toString();
    }
}
