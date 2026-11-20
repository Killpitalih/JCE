package Game;

public record Move(int from, int to, PieceType promotion) {
    public Move(int from, int to) {
        this(from, to, null);
    }
}
