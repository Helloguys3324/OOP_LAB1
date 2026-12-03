package lab3;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public interface Formatter {
    String format(LogLevel level, String name, String message);
}

class PatternFormatter implements Formatter {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Random RANDOM = new Random();
    private static final String[][] PHRASES = {
        {"Inspecting step", "Scanning item", "Checking state"},
        {"Operation completed", "Everything looks good", "All clear"},
        {"Suspicious situation", "Heads up", "Worth checking"},
        {"Operation failed", "Invalid input", "Something went wrong"}
    };

    private String pattern;

    PatternFormatter(String pattern) { this.pattern = pattern; }

    @Override
    public String format(LogLevel level, String name, String message) {
        StringBuilder result = new StringBuilder();
        String now = LocalTime.now().format(TIME_FMT);
        for (int i = 0; i < pattern.length(); i++) {
            char current = pattern.charAt(i);
            if (current == '%' && i + 1 < pattern.length()) {
                char next = pattern.charAt(i + 1);
                if (next == 't') { result.append(now); i++; }
                else if (next == 'l') { result.append(level.name()); i++; }
                else if (next == 'n') { result.append(name); i++; }
                else if (next == 'm') { result.append(message); i++; }
                else if (next == 'r') {
                    String[] options = PHRASES[level.ordinal()];
                    result.append(options[RANDOM.nextInt(options.length)]);
                    i++;
                } else {
                    result.append(current);
                }
            } else {
                result.append(current);
            }
        }
        return result.toString();
    }
}

class JsonFormatter implements Formatter {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    @Override
    public String format(LogLevel level, String name, String message) {
        String now = LocalTime.now().format(TIME_FMT);
        return "{\"time\": \"" + now + "\", \"level\": \"" + level.name()
            + "\", \"logger\": \"" + escape(name) + "\", \"message\": \"" + escape(message) + "\"}";
    }
}
