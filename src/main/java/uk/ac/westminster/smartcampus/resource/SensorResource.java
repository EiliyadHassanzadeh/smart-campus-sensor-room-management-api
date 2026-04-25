package uk.ac.westminster.smartcampus.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import uk.ac.westminster.smartcampus.dto.CreateResponse;
import uk.ac.westminster.smartcampus.exception.LinkedResourceNotFoundException;
import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.repository.InMemoryStore;
import uk.ac.westminster.smartcampus.util.ValidationUtils;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final InMemoryStore store = InMemoryStore.getInstance();

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {
        if (sensor == null) {
            throw new jakarta.ws.rs.BadRequestException("Sensor payload must be provided.");
        }

        String sensorId = ValidationUtils.requireText(sensor.getId(), "Sensor id");
        String type = ValidationUtils.requireText(sensor.getType(), "Sensor type");
        String status = ValidationUtils.normalizeSensorStatus(sensor.getStatus());
        String roomId = ValidationUtils.requireText(sensor.getRoomId(), "Sensor roomId");

        ValidationUtils.rejectDuplicate(store.getSensors().containsKey(sensorId), "Sensor", sensorId);

        Room room = store.getRooms().get(roomId);
        if (room == null) {
            throw new LinkedResourceNotFoundException(
                    "Sensor cannot be created because room '" + roomId + "' does not exist.");
        }

        Sensor newSensor = new Sensor(sensorId, type, status, sensor.getCurrentValue(), roomId);
        store.getSensors().put(sensorId, newSensor);
        store.getOrCreateReadings(sensorId);

        synchronized (room) {
            if (!room.getSensorIds().contains(sensorId)) {
                room.getSensorIds().add(sensorId);
            }
        }

        URI location = uriInfo.getAbsolutePathBuilder().path(sensorId).build();
        CreateResponse response = new CreateResponse(
                "Sensor created successfully.",
                sensorId,
                location.toString(),
                System.currentTimeMillis());

        return Response.created(location).entity(response).build();
    }

    @GET
    public List<Sensor> getSensors(@QueryParam("type") String type) {
        return store.getSensors().values().stream()
                .filter(sensor -> type == null || type.isBlank()
                        || sensor.getType().equalsIgnoreCase(type.trim()))
                .sorted(Comparator.comparing(Sensor::getId))
                .map(this::copySensor)
                .toList();
    }

    @GET
    @Path("/{sensorId}")
    public Sensor getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor '" + sensorId + "' was not found.");
        }
        return copySensor(sensor);
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource sensorReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }

    private Sensor copySensor(Sensor sensor) {
        return new Sensor(sensor.getId(), sensor.getType(), sensor.getStatus(), sensor.getCurrentValue(),
                sensor.getRoomId());
    }
}
