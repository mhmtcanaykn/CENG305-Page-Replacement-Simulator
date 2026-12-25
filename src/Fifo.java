/** FIFO: the victim is the page that was loaded earliest. */
public class Fifo extends Algorithm {
    private final int[] loadTime;

    Fifo(int frames) {
        super(frames);
        loadTime = new int[frames];
    }

    @Override
    void loaded(int frame, int time) {
        loadTime[frame] = time;
    }

    @Override
    int chooseVictim(int time) {
        return indexOfMin(loadTime);
    }
}
