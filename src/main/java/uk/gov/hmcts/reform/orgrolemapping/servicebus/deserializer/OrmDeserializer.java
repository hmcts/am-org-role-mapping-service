package uk.gov.hmcts.reform.orgrolemapping.servicebus.deserializer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import uk.gov.hmcts.reform.orgrolemapping.domain.model.UserRequest;

import java.util.List;

@Slf4j
@Component
public class OrmDeserializer implements Deserializer<UserRequest> {

    private final ObjectMapper mapper;

    public OrmDeserializer(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public UserRequest deserialize(List<byte[]> messageBody) {
        var bytes = messageBody.get(0);
        return deserializeBytes(bytes);
    }

    public UserRequest deserializeBytes(byte[] messageBody) {
        try {
            var message = mapper.writeValueAsString(mapper.readValue(messageBody, Object.class));
            return mapper.readValue(message, UserRequest.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Could not deserialize the received message", e);
        }
    }
}
