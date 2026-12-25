/** OPT: the victim is the page whose next reference is the furthest in the future. */
public class Opt extends Algorithm {
    private final Reference[] references;

    Opt(int frames, Reference[] references) {
        super(frames);
        this.references = references;
    }

    @Override
    int chooseVictim(int time) {
        int victim = 0;
        int furthest = -1;
        for (int f = 0; f < pages.length; f++) {
            int next = nextUse(pages[f], time);
            if (next > furthest) {      // ">" keeps the lowest frame if there is a tie
                furthest = next;
                victim = f;
            }
        }
        return victim;
    }

    /** Position of the next reference to the page, or MAX_VALUE if there is none. */
    private int nextUse(int page, int time) {
        // Reference number "time" is at index time - 1, so index "time" is the one after it.
        for (int i = time; i < references.length; i++) {
            if (references[i].page == page) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }
}
