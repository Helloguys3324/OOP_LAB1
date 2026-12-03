package lab3;

enum CarType { ELECTRIC, GAS }
enum Passengers { PEOPLE, ROBOTS }

public class Car {
    int id;
    CarType type;
    Passengers passengers;
    boolean isDining;
    int consumption;

    public Car(int id, CarType type, Passengers passengers, boolean isDining, int consumption) {
        this.id = id;
        this.type = type;
        this.passengers = passengers;
        this.isDining = isDining;
        this.consumption = consumption;
    }

    @Override
    public String toString() {
        return "Car " + id + " (" + type + ", " + passengers + ", dining=" + isDining + ", cons=" + consumption + ")";
    }
}

class Stats {
    int total, served, rejected, unserved;
    int electric, gas, people, robots;
    int dining, notDining, diningPeople, diningRobots;
    int consElectric, consGas;

    String toJson() {
        return "{\n"
            + "  \"TOTAL\": " + total + ",\n"
            + "  \"SERVED\": " + served + ",\n"
            + "  \"REJECTED\": " + rejected + ",\n"
            + "  \"UNSERVED\": " + unserved + ",\n"
            + "  \"ELECTRIC\": " + electric + ",\n"
            + "  \"GAS\": " + gas + ",\n"
            + "  \"PEOPLE\": " + people + ",\n"
            + "  \"ROBOTS\": " + robots + ",\n"
            + "  \"DINING\": " + dining + ",\n"
            + "  \"NOT_DINING\": " + notDining + ",\n"
            + "  \"DINING_BY\": {\"PEOPLE\": " + diningPeople + ", \"ROBOTS\": " + diningRobots + "},\n"
            + "  \"CONSUMPTION\": {\"ELECTRIC\": " + consElectric + ", \"GAS\": " + consGas + "}\n"
            + "}";
    }
}
