package uk.ac.westminster.smartcampus.util;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new BadRequestException(fieldName + " must not be negative.");
        }
        return value;
    }

    public static double requireFinite(Double value, String fieldName) {
        if (value == null) {
            throw new BadRequestException(fieldName + " must be provided.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new BadRequestException(fieldName + " must be a valid number.");
        }
        return value;
    }

    public static String normalizeSensorStatus(String status) {
        String cleanStatus = requireText(status, "Sensor status").toUpperCase();
        if (!"ACTIVE".equals(cleanStatus) && !"MAINTENANCE".equals(cleanStatus) && !"OFFLINE".equals(cleanStatus)) {
            throw new BadRequestException("Sensor status must be ACTIVE, MAINTENANCE, or OFFLINE.");
        }
        return cleanStatus;
    }

    public static void rejectDuplicate(boolean alreadyExists, String resourceName, String id) {
        if (alreadyExists) {
            throw new WebApplicationException(resourceName + " with id '" + id + "' already exists.",
                    Response.Status.CONFLICT);
        }
    }
}
