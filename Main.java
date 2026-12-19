import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("ошибка: число должно быть от " + min + " до " + max);
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("ошибка: введите целое число");
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int rows, seatsPerRow, users, hold;
        try {
            rows = readInt(sc, "число рядов (1-20): ", 1, 20);
            seatsPerRow = readInt(sc, "мест в ряду (1-30): ", 1, 30);
            users = readInt(sc, "число пользователей (1-100): ", 1, 100);
            hold = readInt(sc, "время удержания брони, мс (100-5000): ", 100, 5000);
        } catch (NoSuchElementException e) {
            System.out.println("Ввод прерван");
            return;
        }
        Hall hall = new Hall(rows, seatsPerRow);
        Statistics stats = new Statistics();
        BookingService service = new BookingService(hall, stats, hold);

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= users; i++) {
            Thread t = new Thread(new UserTask(i, service, rows, seatsPerRow, hold), "user-" + i);
            threads.add(t);
            t.start();
        }
        try {
            for (Thread t : threads) {
                t.join();
            }
            Thread.sleep(hold + 200L); 
            service.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("работа прервана");
            return;
        }

        System.out.println("\nсема зала (. свободно, R бронь, X продано):");
        System.out.print(hall.render());
        System.out.println("\nстатистика:");
        System.out.println(stats);

        int sold = hall.countByStatus(SeatStatus.SOLD);
        int reserved = hall.countByStatus(SeatStatus.RESERVED);
        System.out.println("\nпроверка: продано в зале = " + sold + ", по статистике = " + stats.getSeatsSold()
                + ", остались в брони = " + reserved);
        System.out.println(sold == stats.getSeatsSold() && reserved == 0
                ? "двойных продаж нет, всё согласовано" : "ошибка данные не совпадают");
    }
}