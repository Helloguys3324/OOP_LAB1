package lab3;

import java.util.List;

class NoStationException extends Exception {
    NoStationException(String message) { super(message); }
}

public class Dispatcher {
    private List<CarStation> stations;
    private int serveEvery;
    private Logger logger;
    private int carsCount = 0;

    public Dispatcher(List<CarStation> stations, int serveEvery, Logger logger) {
        this.stations = stations;
        this.serveEvery = serveEvery;
        this.logger = logger;
    }

    public void dispatch(Car car) throws NoStationException {
        boolean found = false;
        try {
            for (CarStation station : stations) {
                if (!station.canServe(car)) continue;
                if (station.isFull()) {
                    logger.warn("Station % is full for car %, trying next", station.name, car.id);
                    continue;
                }
                station.addCar(car);
                found = true;
                break;
            }
            if (!found) {
                throw new NoStationException("No station for car " + car.id + " (" + car.type + ", " + car.passengers + ", dining=" + car.isDining + ")");
            }
        } finally {
            carsCount++;
            if (carsCount >= serveEvery) {
                for (CarStation station : stations) station.serveCars();
                carsCount = 0;
            }
        }
    }

    public void finish() {
        for (CarStation station : stations) station.serveCars();
        carsCount = 0;
    }
}
