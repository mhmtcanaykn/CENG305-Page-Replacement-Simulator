/** AGING: one R bit and one 8-bit counter for each frame, updated at every clock tick. */
public class Aging extends Algorithm {
    private final int tick;                 // T: a clock tick after every T references
    private final boolean[] referenced;     // R bits
    private final int[] counter;            // 0..255

    Aging(int frames, int tick) {
        super(frames);
        this.tick = tick;
        referenced = new boolean[frames];
        counter = new int[frames];
    }

    @Override
    void loaded(int frame, int time) {
        counter[frame] = 0;
        referenced[frame] = true;
    }

    @Override
    void hit(int frame, int time) {
        referenced[frame] = true;
    }

    @Override
    void finished(int time) {
        if (time % tick != 0) {
            return;
        }
        for (int f = 0; f < pages.length; f++) {
            if (pages[f] != EMPTY) {
                counter[f] = counter[f] >> 1;
                if (referenced[f]) {
                    counter[f] = counter[f] | 128;      // R goes into bit 7
                }
                referenced[f] = false;
            }
        }
    }

    @Override
    int chooseVictim(int time) {
        return indexOfMin(counter);
    }
}
