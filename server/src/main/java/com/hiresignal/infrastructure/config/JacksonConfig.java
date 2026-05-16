package com.hiresignal.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.InstantDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.InstantSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Instant;

/**
 * Global Jackson ObjectMapper configuration.
 *
 * <p>Ensures consistent JSON serialization across all API responses:
 * <ul>
 *   <li>Dates/times as ISO-8601 strings (not timestamps)</li>
 *   <li>Null fields omitted from responses</li>
 *   <li>Unknown JSON properties silently ignored (forward-compatibility)</li>
 *   <li>Java {@link Instant} serialized as ISO-8601 UTC strings</li>
 * </ul>
 */
@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(Instant.class, InstantSerializer.INSTANCE);
        javaTimeModule.addDeserializer(Instant.class, InstantDeserializer.INSTANT);

        return JsonMapper.builder()
                .addModule(javaTimeModule)
                // Dates as ISO-8601 strings, not epoch timestamps
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                // Don't fail on unknown JSON fields from clients
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                // Omit null fields from all serialized responses
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                // Enums serialize as their name() string
                .disable(SerializationFeature.WRITE_ENUMS_USING_INDEX)
                // Single-element arrays stay as arrays
                .disable(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED)
                .build();
    }
}
