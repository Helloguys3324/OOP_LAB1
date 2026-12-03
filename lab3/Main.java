package lab3;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String configArg;
        if (args.length == 0) {
            configArg = Files.exists(Path.of("lab3/stations-good.conf"))
                ? "lab3/stations-good.conf"
                : "stations-good.conf";
        } else if (args[0].equals("--test-queues")) {
            Queue<Integer> circular = new CircularQueue<>(3);
            circular.enqueue(1); circular.enqueue(2); circular.enqueue(3);
            try { circular.enqueue(4); } catch (QueueFullException e) { System.out.println("OK full: " + e.getMessage()); }
            System.out.println("Circular: " + circular.dequeue() + " " + circular.dequeue());
            circular.enqueue(4);
            System.out.println("Circular wrap: " + circular.dequeue() + " " + circular.dequeue());

            Queue<String> linked = new LinkedQueue<>();
            linked.enqueue("hello"); linked.enqueue("world");
            System.out.println("Linked: " + linked.dequeue() + " " + linked.dequeue());

            Queue<Integer> dynamic = new DynamicArrayQueue<>(2);
            dynamic.enqueue(10); dynamic.enqueue(20); dynamic.enqueue(30);
            System.out.println("Dynamic: " + dynamic.dequeue() + " " + dynamic.dequeue() + " " + dynamic.dequeue());

            try { linked.dequeue(); } catch (QueueEmptyException e) { System.out.println("OK empty: " + e.getMessage()); }
            return;
        } else {
            configArg = args[0];
        }

        Config config;
        try {
            config = Config.load(configArg);
        } catch (IOException e) {
            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
            return;
        }

        Stats stats = new Stats();
        try (LoggerFactory loggerFactory = new LoggerFactory(config)) {
            Logger mainLog = loggerFactory.create("Main");
            Logger readerLog = loggerFactory.create("CarReader");
            Logger dispatcherLog = loggerFactory.create("Dispatcher");

            int serveEvery = 5;
            String rawEvery = config.get("serve.every");
            if (rawEvery == null || rawEvery.isEmpty()) {
                mainLog.warn("serve.every missing, using 5");
            } else {
                try { serveEvery = Integer.parseInt(rawEvery); }
                catch (NumberFormatException e) { throw new ConfigException("Bad serve.every: " + rawEvery); }
            }

            StationFactory stationFactory = new StationFactory(stats, loggerFactory);
            List<CarStation> stations = new ArrayList<>();
            for (var entry : config.getByPrefix("station.").entrySet()) {
                String stationName = entry.getKey().substring("station.".length());
                try {
                    stations.add(stationFactory.create(stationName, entry.getValue()));
                } catch (ConfigException ex) {
                    mainLog.error("Broken station %: %", entry.getKey(), ex.getMessage());
                }
            }

            String inputPath = config.get("input");
            if (inputPath == null || inputPath.isEmpty()) throw new ConfigException("Missing input in config");
            if (!Files.exists(Path.of(inputPath)) && config.filePath.toAbsolutePath().getParent() != null) {
                Path besideConfig = config.filePath.toAbsolutePath().getParent().resolve(inputPath);
                if (Files.exists(besideConfig)) inputPath = besideConfig.toString();
            }

            CarReader reader = inputPath.toLowerCase().endsWith(".json")
                ? new JsonCarReader(stats, readerLog)
                : new LinesCarReader(stats, readerLog);

            List<Car> cars = reader.readCars(inputPath);
            Dispatcher dispatcher = new Dispatcher(stations, serveEvery, dispatcherLog);
            for (Car car : cars) {
                try {
                    dispatcher.dispatch(car);
                } catch (NoStationException e) {
                    stats.unserved++;
                    dispatcherLog.error("%", e.getMessage());
                }
            }
            dispatcher.finish();
            mainLog.info("Final stats: TOTAL=% SERVED=% REJECTED=% UNSERVED=%", stats.total, stats.served, stats.rejected, stats.unserved);
        } catch (ConfigException | IOException e) {
            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
            return;
        }

        System.out.println("\n" + stats.toJson());
    }
}
