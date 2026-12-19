import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class UserTask implements Runnable {
    private final int userId;
    private final BookingService service;
    private final int rows;
    private final int seatsPerRow;
    private final long holdMillis;
    public UserTask(int userId, BookingService service, int rows, int seatsPerRow, long holdMillis) {
        this.userId = userId;
        this.service = service;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
        this.holdMillis = holdMillis;
    }
    @Override
    public void run() {
        Random rnd = ThreadLocalRandom.current();
        int count = Math.min(1 + rnd.nextInt(3), seatsPerRow);  
        int row = 1 + rnd.nextInt(rows);
        int firstSeat = 1 + rnd.nextInt(seatsPerRow - count + 1);
        try {
            Reservation res = service.reserve(userId, row, firstSeat, count);
            boolean willPay = rnd.nextInt(100) < 70;       
            if (willPay) {
                Thread.sleep(rnd.nextInt((int) (holdMillis * 3 / 2)));
                service.pay(res.getId());
            }
        } catch (BookingException e) {
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
