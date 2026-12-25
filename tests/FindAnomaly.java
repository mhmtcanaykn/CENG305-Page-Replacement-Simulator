import java.util.Arrays;
import java.util.Random;

/**
 * Searches random reference strings for Belady's anomaly:
 * FIFO has more page faults with 4 frames than with 3.
 * Strings that contain the Home Study string are skipped, also if its pages are
 * renamed or if there are other references between them.
 *
 *   javac FindAnomaly.java
 *   java FindAnomaly SEED LENGTH PAGES
 */
public class FindAnomaly {
    static final int[] HOME_STUDY = {1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5};

    public static void main(String[] args) {
        Random random = new Random(Long.parseLong(args[0]));
        int length = Integer.parseInt(args[1]);
        int pages = Integer.parseInt(args[2]);

        for (long tries = 1; ; tries++) {
            int[] s = new int[length];
            for (int i = 0; i < length; i++) {
                do {
                    s[i] = random.nextInt(pages);
                } while (i > 0 && s[i] == s[i - 1]);    // direct repeats are always hits
            }
            int with3 = fifoFaults(s, 3);
            int with4 = fifoFaults(s, 4);
            if (with4 > with3 && !containsHomeStudy(s, 0, 0, new int[6])) {
                System.out.println("Found after " + tries + " strings: FIFO has " + with3
                        + " faults with 3 frames and " + with4 + " with 4 frames");
                StringBuilder line = new StringBuilder();
                for (int page : s) {
                    line.append(page).append(' ');
                }
                System.out.println(line.toString().trim());
                return;
            }
        }
    }

    static int fifoFaults(int[] s, int frames) {
        int[] queue = new int[frames];
        Arrays.fill(queue, -1);
        int oldest = 0;
        int faults = 0;
        for (int page : s) {
            boolean hit = false;
            for (int q : queue) {
                hit = hit || q == page;
            }
            if (!hit) {
                queue[oldest] = page;
                oldest = (oldest + 1) % frames;
                faults++;
            }
        }
        return faults;
    }

    /**
     * Is HOME_STUDY[k..] hidden in s[from..]? name[p] is the page of s that plays the
     * role of page p of the Home Study string, plus 1 (0 = not chosen yet).
     */
    static boolean containsHomeStudy(int[] s, int from, int k, int[] name) {
        if (k == HOME_STUDY.length) {
            return true;
        }
        int p = HOME_STUDY[k];
        for (int i = from; i < s.length; i++) {
            if (name[p] == s[i] + 1) {
                return containsHomeStudy(s, i + 1, k + 1, name);
            }
            if (name[p] == 0 && !contains(name, s[i] + 1)) {
                name[p] = s[i] + 1;
                if (containsHomeStudy(s, i + 1, k + 1, name)) {
                    return true;
                }
                name[p] = 0;
            }
        }
        return false;
    }

    static boolean contains(int[] array, int value) {
        for (int x : array) {
            if (x == value) {
                return true;
            }
        }
        return false;
    }
}
