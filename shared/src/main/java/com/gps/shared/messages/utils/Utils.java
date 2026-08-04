package com.gps.shared.messages.utils;

import com.gps.shared.messages.request.Message;
import com.gps.shared.messages.response.PositionResponse;
import com.gps.shared.messages.response.PositionReceiveResult;
import com.gps.shared.messages.response.RegisterResponse;
import com.gps.shared.messages.response.RegisterResult;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.util.Optional;

@Service
public class Utils {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String serializeMessage(Message message) {
        return objectMapper
                .writeValueAsString(message);
    }

    public String serializeToRegisterResponse(String mac, RegisterResult result) {
        RegisterResponse registerResponse = new RegisterResponse(mac, result);
        return objectMapper
                .writeValueAsString(registerResponse);
    }

    public String serializeToPositionResponse(String mac, PositionReceiveResult result) {
        PositionResponse positionResponse = new PositionResponse(mac, result);
        return objectMapper
                .writeValueAsString(positionResponse);
    }

    public <T> Optional<T> deserialize(String json, Class<T> cl) {

        try {
            T result = objectMapper.readValue(json, cl);
            return Optional.ofNullable(result);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }


    public Optional<RegisterResponse> deserializeJmsMsg(String jmsRegisterResponseMsg) {
        try {
            RegisterResponse registerResponse = objectMapper.readValue(jmsRegisterResponseMsg, RegisterResponse.class);
            return Optional.ofNullable(registerResponse);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    public Optional<PositionResponse> deserializeToPositionResponse(String jmsRegisterResponseMsg) {
        try {
            PositionResponse registerResponse = objectMapper.readValue(jmsRegisterResponseMsg, PositionResponse.class);
            return Optional.ofNullable(registerResponse);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }
}
