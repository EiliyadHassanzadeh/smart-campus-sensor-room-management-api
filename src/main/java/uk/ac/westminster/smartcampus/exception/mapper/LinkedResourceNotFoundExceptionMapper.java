package uk.ac.westminster.smartcampus.exception.mapper;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uk.ac.westminster.smartcampus.dto.ApiErrorResponse;
import uk.ac.westminster.smartcampus.exception.LinkedResourceNotFoundException;

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        int statusCode = 422;
        ApiErrorResponse error = new ApiErrorResponse(
                statusCode,
                "Unprocessable Entity",
                exception.getMessage(),
                uriInfo.getRequestUri().getPath(),
                System.currentTimeMillis());

        return Response.status(statusCode)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
