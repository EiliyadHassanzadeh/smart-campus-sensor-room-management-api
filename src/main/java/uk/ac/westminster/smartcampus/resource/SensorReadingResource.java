package uk.ac.westminster.smartcampus.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import uk.ac.westminster.smartcampus.dto.CreateResponse;
import uk.ac.westminster.smartcampus.dto.SensorReadingRequest;
import uk.ac.westminster.smartcampus.exception.SensorUnavailableException;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.model.SensorReading;
import uk.ac.westminster.smartcampus.repository.InMemoryStore;
import uk.ac.westminster.smartcampus.util.ValidationUtils;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final InMemoryStore store = InMemoryStore.getInstance();
    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public List<SensorReading> getReadings() {
        Sensor sensor = requireSensor();

        return store.getOrCreateReadings(sensor.getId()).stream()
                .sorted(Comparator.comparingLong(SensorReading::getTimestamp))
                .map(this::copyReading)
                .toList();
    }

    @POST
    public Response createReading(SensorReadingRequest request, @Context UriInfo uriInfo) {
        if (request == null) {
            throw new jakarta.ws.rs.BadRequestException("Sensor reading payload must be provided.");
        }

        Sensor sensor = requireSensor();
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor " + sensorId + " is unavailable for new readings while under maintenance.");
        }

        double value = ValidationUtils.requireFinite(request.getValue(), "Reading value");
        long timestamp = request.getTimestamp() == null || request.getTimestamp() <= 0
                ? System.currentTimeMillis()
                : request.getTimestamp();

        SensorReading reading = new SensorReading(UUID.randomUUID().toString(), timestamp, value);

        List<SensorReading> readings = store.getOrCreateReadings(sensorId);
        synchronized (readings) {
            readings.add(reading);
        }
        sensor.setCurrentValue(value);

        URI location = uriInfo.getAbsolutePathBuilder().build();
        CreateResponse response = new CreateResponse(
                "Sensor reading created successfully.",
                reading.getId(),
                location.toString(),
                System.currentTimeMillis());

        return Response.created(location).entity(response).build();
    }

    private Sensor requireSensor() {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor '" + sensorId + "' was not found.");
        }
        return sensor;
    }

    private SensorReading copyReading(SensorReading reading) {
        return new SensorReading(reading.getId(), reading.getTimestamp(), reading.getValue());
    }
}
