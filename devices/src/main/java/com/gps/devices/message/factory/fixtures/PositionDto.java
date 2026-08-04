package com.gps.devices.message.factory.fixtures;

import com.gps.shared.messages.request.Message;

public record PositionDto(String macAddress,
                          double latitude,
                          double longitude,
                          String timestamp) implements Message {

}

