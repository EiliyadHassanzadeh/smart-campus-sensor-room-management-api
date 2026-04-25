package uk.ac.westminster.smartcampus.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;
import org.glassfish.jersey.jackson.JacksonFeature;
import uk.ac.westminster.smartcampus.exception.mapper.GlobalExceptionMapper;
import uk.ac.westminster.smartcampus.exception.mapper.LinkedResourceNotFoundExceptionMapper;
import uk.ac.westminster.smartcampus.exception.mapper.RoomNotEmptyExceptionMapper;
import uk.ac.westminster.smartcampus.exception.mapper.SensorUnavailableExceptionMapper;
import uk.ac.westminster.smartcampus.exception.mapper.WebApplicationExceptionMapper;
import uk.ac.westminster.smartcampus.filter.ApiLoggingFilter;
import uk.ac.westminster.smartcampus.resource.DiscoveryResource;
import uk.ac.westminster.smartcampus.resource.RoomResource;
import uk.ac.westminster.smartcampus.resource.SensorResource;

@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        classes.add(JacksonFeature.class);
        classes.add(DiscoveryResource.class);
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);
        classes.add(ApiLoggingFilter.class);
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(WebApplicationExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);

        return classes;
    }
}
