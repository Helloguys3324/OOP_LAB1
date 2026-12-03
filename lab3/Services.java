package lab3;

interface Refuelable {
    boolean accepts(CarType type);
    void refuel(Car car);
}

interface Dineable {
    boolean accepts(Passengers passengers);
    void serveDinner(Car car);
}

class ElectricStation implements Refuelable {
    private Stats stats;
    private Logger log;

    ElectricStation(Stats stats, Logger log) { this.stats = stats; this.log = log; }

    @Override public boolean accepts(CarType type) { return type == CarType.ELECTRIC; }

    @Override
    public void refuel(Car car) {
        log.trace("Refueling electric car %", car.id);
        stats.electric++;
        stats.consElectric += car.consumption;
    }
}

class GasStation implements Refuelable {
    private Stats stats;
    private Logger log;

    GasStation(Stats stats, Logger log) { this.stats = stats; this.log = log; }

    @Override public boolean accepts(CarType type) { return type == CarType.GAS; }

    @Override
    public void refuel(Car car) {
        log.trace("Refueling gas car %", car.id);
        stats.gas++;
        stats.consGas += car.consumption;
    }
}

class PeopleDinner implements Dineable {
    private Stats stats;
    private Logger log;

    PeopleDinner(Stats stats, Logger log) { this.stats = stats; this.log = log; }

    @Override public boolean accepts(Passengers p) { return p == Passengers.PEOPLE; }

    @Override
    public void serveDinner(Car car) {
        log.trace("Serving dinner to people in car %", car.id);
        stats.dining++;
        stats.diningPeople++;
    }
}

class RobotDinner implements Dineable {
    private Stats stats;
    private Logger log;

    RobotDinner(Stats stats, Logger log) { this.stats = stats; this.log = log; }

    @Override public boolean accepts(Passengers p) { return p == Passengers.ROBOTS; }

    @Override
    public void serveDinner(Car car) {
        log.trace("Serving dinner to robots in car %", car.id);
        stats.dining++;
        stats.diningRobots++;
    }
}

// Null Object instead of checking dining != null everywhere
class NoDining implements Dineable {
    @Override public boolean accepts(Passengers p) { return false; }
    @Override public void serveDinner(Car car) {}
}
