/** CLOCK (second chance): one R bit for each frame and one hand. */
public class Clock extends Algorithm {
    private final boolean[] referenced;     // R bits
    private int hand = 0;

    Clock(int frames) {
        super(frames);
        referenced = new boolean[frames];
    }

    @Override
    void loaded(int frame, int time) {
        referenced[frame] = true;
    }

    @Override
    void hit(int frame, int time) {
        referenced[frame] = true;
    }

    @Override
    int chooseVictim(int time) {
        while (referenced[hand]) {
            referenced[hand] = false;       // second chance
            moveHand();
        }
        int victim = hand;
        moveHand();
        return victim;
    }

    private void moveHand() {
        hand = (hand + 1) % pages.length;
    }
}
