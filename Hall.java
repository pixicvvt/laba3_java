import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Hall {
    private final int rows;
    private final int seatsPerRow;
    private final SeatStatus[][] seats;
    private final Map<Integer, Reservation> active = new HashMap<>();
    private int nextReservationId = 1;

    public Hall(int rows, int seatsPerRow) {
        if (rows <= 0 || seatsPerRow <= 0) {
            throw new IllegalArgumentException("размеры зала должны быть положительными");
        }
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.seats = new SeatStatus[rows][seatsPerRow];
        for (int r = 0; r < rows; r++) {
            for (int s = 0; s < seatsPerRow; s++) {
                seats[r][s] = SeatStatus.FREE;
            }
        }
    }
    public int getRows() { return rows; }
    public int getSeatsPerRow() { return seatsPerRow; }

    public synchronized Reservation reserve(int userId, int row, int firstSeat, int count, long holdMillis)
            throws BookingException {
        if (row < 1 || row > rows) {
            throw new BookingException("нет ряда " + row);
        }
        if (count < 1) {
            throw new BookingException("количество мест должно быть не меньше 1");
        }
        if (firstSeat < 1 || firstSeat + count - 1 > seatsPerRow) {
            throw new BookingException("места выходят за пределы ряда");
        }
        for (int s = firstSeat - 1; s < firstSeat - 1 + count; s++) {
            if (seats[row - 1][s] != SeatStatus.FREE) {
                throw new BookingException("место " + (s + 1) + " в ряду " + row + " уже занято");
            }
        }
        for (int s = firstSeat - 1; s < firstSeat - 1 + count; s++) {
            seats[row - 1][s] = SeatStatus.RESERVED;
        }
        Reservation res = new Reservation(nextReservationId++, userId, row, firstSeat, count,
                System.currentTimeMillis() + holdMillis);
        active.put(res.getId(), res);
        return res;
    }
    public synchronized Reservation confirm(int reservationId) throws BookingException {
        Reservation res = active.get(reservationId);
        if (res == null) {
            throw new BookingException("бронь #" + reservationId + " не найдена (возможно, уже отменена)");
        }
        if (res.isExpired()) {
            release(res);
            active.remove(reservationId);
            throw new BookingException("время оплаты брони #" + reservationId + " истекло");
        }
        for (int s = res.getFirstSeat() - 1; s < res.getFirstSeat() - 1 + res.getCount(); s++) {
            seats[res.getRow() - 1][s] = SeatStatus.SOLD;
        }
        active.remove(reservationId);
        return res;
    }

    public synchronized int releaseExpired() {
        int cancelled = 0;
        Iterator<Reservation> it = active.values().iterator();
        while (it.hasNext()) {
            Reservation res = it.next();
            if (res.isExpired()) {
                release(res);
                it.remove();
                cancelled++;
            }
        }
        return cancelled;
    }
    private void release(Reservation res) {
        for (int s = res.getFirstSeat() - 1; s < res.getFirstSeat() - 1 + res.getCount(); s++) {
            seats[res.getRow() - 1][s] = SeatStatus.FREE;
        }
    }

    public synchronized int countByStatus(SeatStatus status) {
        int n = 0;
        for (SeatStatus[] row : seats) {
            for (SeatStatus st : row) {
                if (st == status) n++;
            }
        }
        return n;
    }
    public synchronized String render() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("ряд %2d: ", r + 1));
            for (int s = 0; s < seatsPerRow; s++) {
                switch (seats[r][s]) {
                    case FREE:     sb.append('.'); break;
                    case RESERVED: sb.append('R'); break;
                    default:       sb.append('X'); break;
                }
                sb.append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
