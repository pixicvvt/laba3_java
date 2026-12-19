import java.util.concurrent.atomic.AtomicInteger;

public class Statistics {
    private final AtomicInteger reservationsOk = new AtomicInteger();
    private final AtomicInteger reservationsFailed = new AtomicInteger();
    private final AtomicInteger paymentsOk = new AtomicInteger();
    private final AtomicInteger paymentsFailed = new AtomicInteger();
    private final AtomicInteger expired = new AtomicInteger();
    private final AtomicInteger seatsSold = new AtomicInteger();

    public void reservationOk() { reservationsOk.incrementAndGet(); }
    public void reservationFailed() { reservationsFailed.incrementAndGet(); }
    public void paymentOk(int seats) { paymentsOk.incrementAndGet(); seatsSold.addAndGet(seats); }
    public void paymentFailed() { paymentsFailed.incrementAndGet(); }
    public void expired(int n) { expired.addAndGet(n); }

    public int getSeatsSold() { return seatsSold.get(); }

    @Override
    public String toString() {
        return "успешных бронирований: " + reservationsOk.get() + "\n"
             + "неуспешных бронирований: " + reservationsFailed.get() + "\n"
             + "оплачено броней: " + paymentsOk.get() + " (мест: " + seatsSold.get() + ")\n"
             + "неудачных оплат: " + paymentsFailed.get() + "\n"
             + "отменено по таймауту: " + expired.get();
    }
}