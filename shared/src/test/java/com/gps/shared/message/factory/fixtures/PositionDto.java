package com.gps.shared.message.factory.fixtures;

import com.gps.shared.messages.Message;

public record PositionDto(String macAddress,
                          double latitude,
                          double longitude,
                          String timestamp) implements Message {

}

