package base;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public final class GardenLog {

    // One line per occurrence, fixed columns so the file can be read, grepped
    // or sorted. Buffered and appended in blocks, a 24 hour run is millions of
    // lines, so holding them all in memory is not an option.

    public static final String WEATHER = "WEATHER";
    public static final String WATER   = "WATER";
    public static final String GROWTH  = "GROWTH";
    public static final String FRUIT   = "FRUIT";
    public static final String PEST    = "PEST";
    public static final String DEATH   = "DEATH";
    public static final String GARDEN  = "GARDEN";
    public static final String TENDING = "TENDING";

    private static final List<String> buffer = new ArrayList<>();
    private static Path file = Path.of("garden-log.txt");
    private static int flushEvery = 400;
    private static float day = 0;
    private static String phase = "Day";
    private static boolean started = false;
    private static long written = 0;

    static {
        // a 24 hour run may be killed rather than closed. flush what is
        // buffered on the way out either way.
        Runtime.getRuntime().addShutdownHook(new Thread(GardenLog::flush));
    }

    private GardenLog() {
    }

    public static void setFile(Path p) {
        file = p;
    }

    public static void clock(float currentDay, String dayOrNight) {
        day = currentDay;
        phase = dayOrNight;
    }

    public static void event(String category, String actor, String detail) {
        buffer.add(String.format("%9.1f | %-5s | %-7s | %-18s | %s",
                day, phase, category, actor, detail));
        if (buffer.size() >= flushEvery) flush();
    }

    public static void flush() {
        if (buffer.isEmpty()) return;
        List<String> out = new ArrayList<>();
        if (!started) {
            out.add("      DAY | PHASE | EVENT   | ACTOR              | DETAIL");
            out.add("----------+-------+---------+--------------------+--------------------------------");
            started = true;
        }
        out.addAll(buffer);
        written += buffer.size();
        buffer.clear();
        try {
            Files.write(file, out, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // never take the garden down over a log write
            System.err.println("garden log write failed: " + e.getMessage());
        }
    }

    public static long count() {
        return written + buffer.size();
    }
}
