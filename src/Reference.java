/** One entry of the reference string, for example "4" (read) or "4w" (write). */
public class Reference {
    final String text;      // exactly as written in the input file
    final int page;         // 0..99
    final boolean write;

    Reference(String text, int page, boolean write) {
        this.text = text;
        this.page = page;
        this.write = write;
    }
}
