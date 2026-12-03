package lab3;

public class StationFactory {
    private Stats stats;
    private LoggerFactory loggerFactory;
    private Logger logger;

    public StationFactory(Stats stats, LoggerFactory loggerFactory) {
        this.stats = stats;
        this.loggerFactory = loggerFactory;
        this.logger = loggerFactory.create("StationFactory");
    }

    public CarStation create(String name, String line) throws ConfigException {
        String[] parts = line.trim().split("\\s+");
        if (parts.length < 3 || parts.length > 4) throw new ConfigException("station." + name + ": bad line '" + line + "'");

        Logger serviceLogger = loggerFactory.create("Service:" + name);

        Refuelable fuel;
        if (parts[0].equalsIgnoreCase("ELECTRIC")) fuel = new ElectricStation(stats, serviceLogger);
        else if (parts[0].equalsIgnoreCase("GAS")) fuel = new GasStation(stats, serviceLogger);
        else throw new ConfigException("station." + name + ": unknown fuel " + parts[0]);

        Dineable dining;
        if (parts[1].equalsIgnoreCase("PEOPLE")) dining = new PeopleDinner(stats, serviceLogger);
        else if (parts[1].equalsIgnoreCase("ROBOTS")) dining = new RobotDinner(stats, serviceLogger);
        else if (parts[1].equalsIgnoreCase("NONE")) dining = new NoDining();
        else throw new ConfigException("station." + name + ": unknown restaurant " + parts[1]);

        Queue<Car> queue;
        String queueType = parts[2].toLowerCase();
        if (queueType.equals("circular")) {
            if (parts.length < 4) throw new ConfigException("station." + name + ": circular needs capacity");
            int capacity;
            try { capacity = Integer.parseInt(parts[3]); }
            catch (NumberFormatException e) { throw new ConfigException("station." + name + ": bad capacity " + parts[3]); }
            if (capacity <= 0) throw new ConfigException("station." + name + ": capacity <= 0");
            queue = new CircularQueue<>(capacity);
        } else if (queueType.equals("linked")) {
            queue = new LinkedQueue<>(); // linked ignores optional 0
        } else if (queueType.equals("array")) {
            if (parts.length == 4) {
                int capacity;
                try { capacity = Integer.parseInt(parts[3]); }
                catch (NumberFormatException e) { throw new ConfigException("station." + name + ": bad capacity " + parts[3]); }
                queue = new DynamicArrayQueue<>(capacity);
            } else {
                queue = new DynamicArrayQueue<>();
            }
        } else {
            throw new ConfigException("station." + name + ": unknown queue " + parts[2]);
        }

        String queueDesc = parts.length == 4 ? parts[2] + " " + parts[3] : parts[2];
        logger.info("Built station % (%, %, %)", name, parts[0], parts[1], queueDesc);
        return new CarStation(name, queue, fuel, dining, stats, loggerFactory.create("Station:" + name));
    }
}
