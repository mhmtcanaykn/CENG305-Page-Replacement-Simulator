/** LRU: the victim is the page whose last reference is the earliest. */
public class Lru extends Algorithm {
    private final int[] lastUse;

    Lru(int frames) {
        super(frames);
        lastUse = new int[frames];
    }

    @Override
    void loaded(int frame, int time) {
        lastUse[frame] = time;
    }

    @Override
    void hit(int frame, int time) {
        lastUse[frame] = time;
    }

    @Override
    int chooseVictim(int time) {
        return indexOfMin(lastUse);
    }
}
