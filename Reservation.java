public class Reservation {
    private final int id;
    private final int userId;
    private final int row;         
    private final int firstSeat;    
    private final int count;        
    private final long expiresAt;   

    public Reservation(int id, int userId, int row, int firstSeat, int count, long expiresAt) {
        this.id = id;
        this.userId = userId;
        this.row = row;
        this.firstSeat = firstSeat;
        this.count = count;
        this.expiresAt = expiresAt;
    }
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getRow() { return row; }
    public int getFirstSeat() { return firstSeat; }
    public int getCount() { return count; }
    public long getExpiresAt() { return expiresAt; }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }
    @Override
    public String toString() {
        return "Бронь #" + id + " (пользователь " + userId + ", ряд " + row
                + ", места " + firstSeat + "-" + (firstSeat + count - 1) + ")";
    }
}