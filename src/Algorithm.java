/**
 * The part that is the same for all algorithms: looking for the page, filling
 * empty frames, the M bits and the two counters. A subclass only decides which
 * frame is the victim and keeps the data it needs for that decision.
 */
public abstract class Algorithm {
    static final int EMPTY = -1;

    final int[] pages;          // page in each frame, or EMPTY
    final boolean[] modified;   // M bit of each frame
    int pageFaults = 0;
    int writeBacks = 0;

    Algorithm(int frames) {
        pages = new int[frames];
        modified = new boolean[frames];
        for (int f = 0; f < frames; f++) {
            pages[f] = EMPTY;
        }
    }

    /** Chooses a victim. Only called when all frames are full. */
    abstract int chooseVictim(int time);

    /** Called after a page was loaded into the frame. */
    void loaded(int frame, int time) { }

    /** Called after a hit in the frame. */
    void hit(int frame, int time) { }

    /** Called when the reference has been completely handled. */
    void finished(int time) { }

    /**
     * Handles one reference. The time of the first reference is 1.
     * Returns "-" for a hit, "F" for a page fault, "FW" for a page fault with a write-back.
     */
    String access(Reference ref, int time) {
        String result = "-";
        int frame = find(ref.page);
        if (frame >= 0) {
            if (ref.write) {
                modified[frame] = true;
            }
            hit(frame, time);
        } else {
            result = "F";
            pageFaults++;
            frame = find(EMPTY);            // the lowest-numbered empty frame
            if (frame < 0) {
                frame = chooseVictim(time);
                if (modified[frame]) {
                    writeBacks++;
                    result = "FW";
                }
            }
            pages[frame] = ref.page;
            modified[frame] = ref.write;
            loaded(frame, time);
        }
        finished(time);
        return result;
    }

    private int find(int page) {
        for (int f = 0; f < pages.length; f++) {
            if (pages[f] == page) {
                return f;
            }
        }
        return -1;
    }

    /** Index of the smallest value; the lowest index if there is a tie. */
    static int indexOfMin(int[] values) {
        int best = 0;
        for (int i = 1; i < values.length; i++) {
            if (values[i] < values[best]) {
                best = i;
            }
        }
        return best;
    }
}
