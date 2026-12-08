package base;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class GardenLog {
    public static final String WEATHER = "WEATHER";
    public static final String WATER   = "WATER";
    public static final String GROWTH  = "GROWTH";
    public static final String FRUIT   = "FRUIT";
    public static final String PEST    = "PEST";
    public static final String DEATH   = "DEATH";
    public static final String GARDEN  = "GARDEN";
    public static final String TENDING = "TENDING";
    public static final String API     = "API";
    public static final String STATE   = "STATE";

    private static Path file = Path.of("garden-log.txt");
    private static BufferedWriter out;
    private static float day = 0;
    private static String phase = "Day";
    private static long written = 0;
    private static final java.util.Map<String, Integer> tallies = new java.util.HashMap<>();
    private static int tallyEvery = 50;

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(GardenLog::close));
    }

    private GardenLog() {
    }

    public static void setFile(Path p) {
        close();
        file = p;
    }

    public static void clock(float currentDay, String dayOrNight) {
        day = currentDay;
        phase = dayOrNight;
    }

    public static void event(String category, String actor, String detail) {
        try {
            if (out == null) open();
            out.write(String.format("%9.1f | %-5s | %-7s | %-18s | %s",
                    day, phase, category, actor, detail));
            out.newLine();
            written++;
            if (written % 200 == 0) out.flush();
        } catch (IOException e) {
            System.err.println("garden log write failed: " + e.getMessage());
        }
    }

    public static void tally(String category, String actor, String what) {
        tally(category, actor, what, tallyEvery);
    }

    public static void tally(String category, String actor, String what, int every) {
        String key = category + "|" + actor + "|" + what;
        int n = tallies.merge(key, 1, Integer::sum);
        if (n == 1) {
            event(category, actor, what);
        } else if (n % every == 0) {
            event(category, actor, what + "  [" + n + " so far]");
        }
    }

    public static void setTallyEvery(int n) {
        tallyEvery = Math.max(1, n);
    }

    private static void open() throws IOException {
        boolean fresh = !Files.exists(file) || Files.size(file) == 0;
        out = Files.newBufferedWriter(file, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        if (fresh) {
            out.write("      DAY | PHASE | EVENT   | ACTOR              | DETAIL");
            out.newLine();
            out.write("----------+-------+---------+--------------------+--------------------------------");
            out.newLine();
        }
    }

    public static void flush() {
        try {
            if (out != null) out.flush();
        } catch (IOException e) {
            System.err.println("garden log flush failed: " + e.getMessage());
        }
    }

    public static void close() {
        try {
            if (out != null) {
                out.flush();
                out.close();
                out = null;
            }
        } catch (IOException e) {
            System.err.println("garden log close failed: " + e.getMessage());
        }
    }

    public static long count() {
        return written;
    }
}
