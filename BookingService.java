import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BookingService {
    private final Hall hall;
    private final Statistics stats;
    private final long holdMillis;
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "cleaner");
        t.setDaemon(true);
        return t;
    });
    public BookingService(Hall hall, Statistics stats, long holdMillis) {
        this.hall = hall;
        this.stats = stats;
        this.holdMillis = holdMillis;
        cleaner.scheduleAtFixedRate(this::cleanExpired, 50, 50, TimeUnit.MILLISECONDS);
    }

    public Reservation reserve(int userId, int row, int firstSeat, int count) throws BookingException {
        try {
            Reservation res = hall.reserve(userId, row, firstSeat, count, holdMillis);
            stats.reservationOk();
            return res;
        } catch (BookingException e) {
            stats.reservationFailed();
            throw e;
        }
    }

    public void pay(int reservationId) throws BookingException {
        try {
            Reservation res = hall.confirm(reservationId);
            stats.paymentOk(res.getCount());
        } catch (BookingException e) {
            stats.paymentFailed();
            throw e;
        }
    }

    private void cleanExpired() {
        int n = hall.releaseExpired();
        if (n > 0) {
            stats.expired(n);
        }
    }
    public void shutdown() throws InterruptedException {
        cleaner.shutdown();
        cleaner.awaitTermination(1, TimeUnit.SECONDS);
        cleanExpired(); 
    }
}

