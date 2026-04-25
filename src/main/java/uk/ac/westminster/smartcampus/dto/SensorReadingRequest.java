package uk.ac.westminster.smartcampus.dto;

public class SensorReadingRequest {

    private Double value;
    private Long timestamp;

    public SensorReadingRequest() {
    }

    public SensorReadingRequest(Double value, Long timestamp) {
        this.value = value;
        this.timestamp = timestamp;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
