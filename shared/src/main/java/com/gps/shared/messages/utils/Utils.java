package com.gps.shared.messages.utils;

import com.gps.shared.messages.Message;
import com.gps.shared.messages.response.PositionResponseDto;
import com.gps.shared.messages.response.RegisterResponseDto;
import com.gps.shared.messages.response.MessageResult;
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

    public String serialize(String mac, MessageResult result, Class<? extends Message> cl) {

        if(cl.isAssignableFrom(RegisterResponseDto.class)) {
            RegisterResponseDto registerResponseDto = new RegisterResponseDto(mac, result);
            return objectMapper
                    .writeValueAsString(registerResponseDto);
        }
        else if (cl.isAssignableFrom(PositionResponseDto.class)) {
            PositionResponseDto positionResponseDto = new PositionResponseDto(mac, result);
            return objectMapper
                    .writeValueAsString(positionResponseDto);
        }
        else {
            return "";
        }
    }

    public <T> Optional<T> deserialize(String json, Class<T> cl) {
        try {
            T result = objectMapper.readValue(json, cl);
            return Optional.ofNullable(result);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    public Optional<RegisterResponseDto> deserializeJmsMsg(String jmsRegisterResponseMsg) {
        try {
            RegisterResponseDto registerResponseDto = objectMapper.readValue(jmsRegisterResponseMsg, RegisterResponseDto.class);
            return Optional.ofNullable(registerResponseDto);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    public Optional<PositionResponseDto> deserializeToPositionResponse(String jmsRegisterResponseMsg) {
        try {
            PositionResponseDto registerResponse = objectMapper.readValue(jmsRegisterResponseMsg, PositionResponseDto.class);
            return Optional.ofNullable(registerResponse);
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }
}
