package com.gps.shared.messages.response;

import com.gps.shared.Constants;
import com.gps.shared.messages.Message;
import java.util.Objects;

public record RegisterResponseDto(
        String macAddress,
        MessageResult messageResult) implements Message {

    public RegisterResponseDto {
        if (Objects.isNull(macAddress) || macAddress.isEmpty()) {
            throw new IllegalArgumentException(Constants.NOT_DEFINED_ADDRESS);
        }
        if (Objects.isNull(messageResult)) {
            throw new IllegalArgumentException("register result empty");
        }
    }
}
