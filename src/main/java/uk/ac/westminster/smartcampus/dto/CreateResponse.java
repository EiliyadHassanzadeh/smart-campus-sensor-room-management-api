package uk.ac.westminster.smartcampus.dto;

public class CreateResponse {

    private String message;
    private String id;
    private String location;
    private long timestamp;

    public CreateResponse() {
    }

    public CreateResponse(String message, String id, String location, long timestamp) {
        this.message = message;
        this.id = id;
        this.location = location;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
