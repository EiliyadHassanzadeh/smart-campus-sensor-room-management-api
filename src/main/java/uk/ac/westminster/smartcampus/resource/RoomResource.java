package uk.ac.westminster.smartcampus.resource;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import uk.ac.westminster.smartcampus.dto.CreateResponse;
import uk.ac.westminster.smartcampus.exception.RoomNotEmptyException;
import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.repository.InMemoryStore;
import uk.ac.westminster.smartcampus.util.ValidationUtils;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final InMemoryStore store = InMemoryStore.getInstance();

    @GET
    public List<Room> getAllRooms() {
        return store.getRooms().values().stream()
                .sorted(Comparator.comparing(Room::getId))
                .map(this::copyRoom)
                .toList();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room, @Context UriInfo uriInfo) {
        if (room == null) {
            throw new jakarta.ws.rs.BadRequestException("Room payload must be provided.");
        }

        String roomId = ValidationUtils.requireText(room.getId(), "Room id");
        String name = ValidationUtils.requireText(room.getName(), "Room name");
        int capacity = ValidationUtils.requireNonNegative(room.getCapacity(), "Room capacity");

        ValidationUtils.rejectDuplicate(store.getRooms().containsKey(roomId), "Room", roomId);

        Room newRoom = new Room(roomId, name, capacity, new ArrayList<>());
        store.getRooms().put(roomId, newRoom);

        URI location = uriInfo.getAbsolutePathBuilder().path(roomId).build();
        CreateResponse response = new CreateResponse(
                "Room created successfully.",
                roomId,
                location.toString(),
                System.currentTimeMillis());

        return Response.created(location).entity(response).build();
    }

    @GET
    @Path("/{roomId}")
    public Room getRoomById(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
        if (room == null) {
            throw new NotFoundException("Room '" + roomId + "' was not found.");
        }
        return copyRoom(room);
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
        if (room == null) {
            throw new NotFoundException("Room '" + roomId + "' was not found.");
        }

        synchronized (room) {
            if (!room.getSensorIds().isEmpty()) {
                throw new RoomNotEmptyException(
                        "Room " + roomId + " cannot be deleted because it still contains assigned sensors.");
            }
            store.getRooms().remove(roomId);
        }

        return Response.noContent().build();
    }

    private Room copyRoom(Room room) {
        synchronized (room) {
            return new Room(room.getId(), room.getName(), room.getCapacity(), new ArrayList<>(room.getSensorIds()));
        }
    }
}
