package com.gps.shared.messages.response;

import com.gps.shared.messages.Message;

import java.util.Objects;

public record PositionResponseDto(String macAddress,
                                  MessageResult positionResult) implements Message
{

    public PositionResponseDto {
        if (Objects.isNull(macAddress) || macAddress.isEmpty()) {
            throw new IllegalArgumentException("address is null");
        }

        if (Objects.isNull(positionResult)) {
            throw new IllegalArgumentException("receive result null");
        }
    }
}


