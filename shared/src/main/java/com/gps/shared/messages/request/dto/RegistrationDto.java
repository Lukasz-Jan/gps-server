package com.gps.shared.messages.request.dto;

import com.gps.shared.Constants;
import com.gps.shared.messages.DeviceType;
import com.gps.shared.messages.request.Message;

import java.util.Objects;

public record RegistrationDto(String macAddress,
                              String brand,
                              String owner,
                              DeviceType deviceType) implements Message
{
    public RegistrationDto {
        if (Objects.isNull(macAddress) || macAddress.isEmpty()) {
            throw new IllegalArgumentException(Constants.NOT_DEFINED_ADDRESS);
        }
        if (Objects.isNull(brand) || brand.isEmpty()) {
            throw new IllegalArgumentException("brand name empty");
        }
        if (Objects.isNull(owner) || owner.isEmpty()) {
            throw new IllegalArgumentException(Constants.NO_OWNER_IN_MSG);
        }
        if (Objects.isNull(deviceType)) {
            throw new IllegalArgumentException("device type empty");
        }
    }
}