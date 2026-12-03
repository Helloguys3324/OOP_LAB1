package lab3;

import java.io.*;
import java.nio.file.*;
import java.util.*;

class InvalidCarException extends Exception {
    InvalidCarException(String reason) { super(reason); }
}

public interface CarReader {
    List<Car> readCars(String filePath) throws IOException;
}

class LinesCarReader implements CarReader {
    private Stats stats;
    private Logger logger;

    LinesCarReader(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public List<Car> readCars(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) throw new FileNotFoundException("No such file: " + filePath);

        List<Car> cars = new ArrayList<>();
        List<String> lines = Files.readAllLines(path);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            stats.total++;
            try {
                Car car = parseLine(line, i + 1);
                logger.trace("Read %", car);
                cars.add(car);
            } catch (InvalidCarException e) {
                stats.rejected++;
                logger.error("Car rejected: %", e.getMessage());
            }
        }
        return cars;
    }

    private Car parseLine(String line, int lineNum) throws InvalidCarException {
        String[] words = line.split("\\s+");
        if (words.length != 5) throw new InvalidCarException("line " + lineNum + ": expected 5 fields, got " + words.length);

        int id;
        try { id = Integer.parseInt(words[0]); }
        catch (NumberFormatException e) { throw new InvalidCarException("line " + lineNum + ": bad id " + words[0]); }

        CarType type;
        try { type = CarType.valueOf(words[1]); }
        catch (IllegalArgumentException e) { throw new InvalidCarException("car " + id + ": unknown type " + words[1]); }

        if (words[2].equalsIgnoreCase("null")) throw new InvalidCarException("car " + id + ": passengers is null");
        Passengers passengers;
        try { passengers = Passengers.valueOf(words[2]); }
        catch (IllegalArgumentException e) { throw new InvalidCarException("car " + id + ": bad passengers " + words[2]); }

        boolean isDining;
        if (words[3].equals("true")) isDining = true;
        else if (words[3].equals("false")) isDining = false;
        else throw new InvalidCarException("car " + id + ": bad boolean " + words[3]);

        int consumption;
        try { consumption = Integer.parseInt(words[4]); }
        catch (NumberFormatException e) { throw new InvalidCarException("car " + id + ": consumption not a number " + words[4]); }
        if (consumption < 0) throw new InvalidCarException("car " + id + ": negative consumption " + consumption);

        return new Car(id, type, passengers, isDining, consumption);
    }
}

// quick json reader without external libs
class JsonCarReader implements CarReader {
    private Stats stats;
    private Logger logger;

    JsonCarReader(Stats stats, Logger logger) {
        this.stats = stats;
        this.logger = logger;
    }

    @Override
    public List<Car> readCars(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) throw new FileNotFoundException("No such file: " + filePath);

        String content = Files.readString(path);
        List<Car> cars = new ArrayList<>();
        int pos = 0;
        int entryIndex = 0;

        while (true) {
            int openBrace = content.indexOf('{', pos);
            if (openBrace == -1) break;
            int closeBrace = content.indexOf('}', openBrace);
            if (closeBrace == -1) break;
            pos = closeBrace + 1;
            entryIndex++;
            stats.total++;
            try {
                Car car = parseObject(content.substring(openBrace + 1, closeBrace), entryIndex);
                logger.trace("Read %", car);
                cars.add(car);
            } catch (InvalidCarException e) {
                stats.rejected++;
                logger.error("Car rejected: %", e.getMessage());
            }
        }
        return cars;
    }

    private Car parseObject(String rawObject, int entryIndex) throws InvalidCarException {
        Map<String, String> fields = new HashMap<>();
        for (String pair : rawObject.split(",")) {
            int colon = pair.indexOf(':');
            if (colon == -1) continue;
            String key = unquote(pair.substring(0, colon).trim());
            String value = pair.substring(colon + 1).trim();
            fields.put(key, value);
        }

        if (!fields.containsKey("id")) throw new InvalidCarException("obj #" + entryIndex + ": missing id");
        int id;
        try { id = Integer.parseInt(fields.get("id")); }
        catch (NumberFormatException e) { throw new InvalidCarException("obj #" + entryIndex + ": bad id"); }

        String rawType = fields.get("type");
        if (rawType == null || rawType.equals("null")) throw new InvalidCarException("car " + id + ": missing type");
        CarType type;
        try { type = CarType.valueOf(unquote(rawType)); }
        catch (IllegalArgumentException e) { throw new InvalidCarException("car " + id + ": unknown type " + unquote(rawType)); }

        String rawPassengers = fields.get("passengers");
        if (rawPassengers == null || rawPassengers.equals("null")) throw new InvalidCarException("car " + id + ": passengers is null");
        Passengers passengers;
        try { passengers = Passengers.valueOf(unquote(rawPassengers)); }
        catch (IllegalArgumentException e) { throw new InvalidCarException("car " + id + ": bad passengers " + unquote(rawPassengers)); }

        String rawDining = fields.get("isDining");
        if (rawDining == null) throw new InvalidCarException("car " + id + ": missing isDining");
        boolean isDining;
        if (rawDining.equals("true")) isDining = true;
        else if (rawDining.equals("false")) isDining = false;
        else throw new InvalidCarException("car " + id + ": bad isDining " + rawDining);

        String rawConsumption = fields.get("consumption");
        if (rawConsumption == null || rawConsumption.startsWith("\"")) throw new InvalidCarException("car " + id + ": consumption not a number " + rawConsumption);
        int consumption;
        try { consumption = Integer.parseInt(rawConsumption); }
        catch (NumberFormatException e) { throw new InvalidCarException("car " + id + ": consumption not a number " + rawConsumption); }
        if (consumption < 0) throw new InvalidCarException("car " + id + ": negative consumption " + consumption);

        return new Car(id, type, passengers, isDining, consumption);
    }

    private String unquote(String text) {
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) return text.substring(1, text.length() - 1);
        return text;
    }
}
