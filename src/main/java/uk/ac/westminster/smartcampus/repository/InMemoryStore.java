package uk.ac.westminster.smartcampus.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.model.SensorReading;

public final class InMemoryStore {

    private static final InMemoryStore INSTANCE = new InMemoryStore();

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    private InMemoryStore() {
        seedData();
    }

    public static InMemoryStore getInstance() {
        return INSTANCE;
    }

    public Map<String, Room> getRooms() {
        return rooms;
    }

    public Map<String, Sensor> getSensors() {
        return sensors;
    }

    public Map<String, List<SensorReading>> getSensorReadings() {
        return sensorReadings;
    }

    public List<SensorReading> getOrCreateReadings(String sensorId) {
        return sensorReadings.computeIfAbsent(sensorId, key -> Collections.synchronizedList(new ArrayList<>()));
    }

    private void seedData() {
        Room library = new Room("LIB-301", "Library Silent Study Room", 40, new ArrayList<>());
        Room lab = new Room("LAB-110", "Computer Lab 110", 32, new ArrayList<>());
        Room lecture = new Room("ENG-210", "Engineering Lecture Room", 120, new ArrayList<>());

        rooms.put(library.getId(), library);
        rooms.put(lab.getId(), lab);
        rooms.put(lecture.getId(), lecture);

        Sensor tempSensor = new Sensor("TEMP-001", "Temperature", "ACTIVE", 21.4, "LIB-301");
        Sensor occupancySensor = new Sensor("OCC-101", "Occupancy", "MAINTENANCE", 18, "LAB-110");
        Sensor co2Sensor = new Sensor("CO2-201", "CO2", "ACTIVE", 415.5, "ENG-210");

        sensors.put(tempSensor.getId(), tempSensor);
        sensors.put(occupancySensor.getId(), occupancySensor);
        sensors.put(co2Sensor.getId(), co2Sensor);

        addSensorToRoom(library, tempSensor.getId());
        addSensorToRoom(lab, occupancySensor.getId());
        addSensorToRoom(lecture, co2Sensor.getId());

        getOrCreateReadings("TEMP-001").add(new SensorReading("read-1001", 1730000000000L, 20.9));
        getOrCreateReadings("TEMP-001").add(new SensorReading("read-1002", 1730003600000L, 21.4));
        getOrCreateReadings("OCC-101").add(new SensorReading("read-1003", 1730007200000L, 18));
        getOrCreateReadings("CO2-201").add(new SensorReading("read-1004", 1730010800000L, 402.8));
        getOrCreateReadings("CO2-201").add(new SensorReading("read-1005", 1730014400000L, 415.5));
    }

    private void addSensorToRoom(Room room, String sensorId) {
        synchronized (room) {
            room.getSensorIds().add(sensorId);
        }
    }
}
