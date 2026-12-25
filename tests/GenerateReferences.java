import java.util.Random;

/**
 * Generates the input file of test 10: a reference string with locality.
 * The program works on a group of WORKING_SET neighbouring pages for PHASE
 * references and then moves to another group. A few references go to any page.
 *
 *   javac GenerateReferences.java
 *   java GenerateReferences SEED > t10_long.txt
 */
public class GenerateReferences {
    static final int REFERENCES = 600;
    static final int PAGES = 30;
    static final int WORKING_SET = 7;
    static final int PHASE = 60;

    public static void main(String[] args) {
        Random random = new Random(Long.parseLong(args[0]));
        StringBuilder out = new StringBuilder("6\n5\n");
        int start = 0;
        for (int i = 0; i < REFERENCES; i++) {
            if (i % PHASE == 0) {
                start = random.nextInt(PAGES);
            }
            int page;
            if (random.nextInt(100) < 85) {
                page = (start + random.nextInt(WORKING_SET)) % PAGES;
            } else {
                page = random.nextInt(PAGES);
            }
            out.append(page);
            if (random.nextInt(100) < 30) {
                out.append('w');
            }
            out.append(i % 20 == 19 ? '\n' : ' ');
        }
        System.out.print(out);
    }
}
