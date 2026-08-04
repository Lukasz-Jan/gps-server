package com.gps.register.forwarder.rest.fixtures;

import com.gps.shared.messages.DeviceType;
import com.gps.shared.messages.request.Message;

public record UnvalidatedRegistrationDto(String macAddress,
                                         String brand,
                                         String owner,
                                         DeviceType deviceType) implements Message {
}