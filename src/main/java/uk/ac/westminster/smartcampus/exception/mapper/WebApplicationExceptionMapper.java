package uk.ac.westminster.smartcampus.exception.mapper;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uk.ac.westminster.smartcampus.dto.ApiErrorResponse;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException exception) {
        int statusCode = exception.getResponse().getStatus();
        Response.Status status = Response.Status.fromStatusCode(statusCode);
        String reason = status == null ? "Error" : status.getReasonPhrase();
        String message = buildMessage(exception, statusCode);

        ApiErrorResponse error = new ApiErrorResponse(
                statusCode,
                reason,
                message,
                uriInfo.getRequestUri().getPath(),
                System.currentTimeMillis());

        return Response.status(statusCode)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }

    private String buildMessage(WebApplicationException exception, int statusCode) {
        String message = exception.getMessage();
        if (message != null && !message.isBlank() && !message.startsWith("HTTP ")) {
            return message;
        }

        if (statusCode == Response.Status.NOT_FOUND.getStatusCode()) {
            return "Requested resource was not found.";
        }
        if (statusCode == Response.Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode()) {
            return "Unsupported media type. This endpoint only accepts application/json.";
        }
        if (statusCode == Response.Status.BAD_REQUEST.getStatusCode()) {
            return "The request is invalid or missing required fields.";
        }

        return "The request could not be processed.";
    }
}
