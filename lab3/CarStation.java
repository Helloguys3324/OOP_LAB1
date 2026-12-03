package lab3;

public class CarStation {
    String name;
    private Queue<Car> queue;
    private Refuelable fuel;
    private Dineable dining;
    private Stats stats;
    private Logger logger;

    public CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining, Stats stats, Logger logger) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
        this.stats = stats;
        this.logger = logger;
    }

    public boolean canServe(Car car) {
        if (!fuel.accepts(car.type)) return false;
        if (car.isDining) return dining.accepts(car.passengers);
        return true;
    }

    public boolean isFull() { return queue.isFull(); }

    public void addCar(Car car) {
        queue.enqueue(car);
        logger.trace("Car % added to % queue (size=%)", car.id, name, queue.size());
    }

    public void serveCars() {
        int servedNow = 0;
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.isDining) dining.serveDinner(car);
            fuel.refuel(car);
            stats.served++;
            if (car.passengers == Passengers.PEOPLE) stats.people++; else stats.robots++;
            if (!car.isDining) stats.notDining++;
            servedNow++;
        }
        if (servedNow > 0) logger.info("Station % served % cars", name, servedNow);
    }
}
