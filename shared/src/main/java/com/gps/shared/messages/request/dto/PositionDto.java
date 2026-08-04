package com.gps.shared.messages.request.dto;

import com.gps.shared.Constants;
import com.gps.shared.messages.request.Message;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public record PositionDto(String macAddress,
                          double latitude,
                          double longitude,
                          String timestamp) implements Message {

    public PositionDto {
        if (Objects.isNull(macAddress) || macAddress.isEmpty()) {
            throw new IllegalArgumentException(Constants.NOT_DEFINED_ADDRESS);
        }
        if (Math.abs(latitude) > (Math.PI) / 2) {
            throw new IllegalArgumentException("Latitude behind range");
        }
        if (Math.abs(longitude) > (Math.PI)) {
            throw new IllegalArgumentException("Longitude behind range");
        }

        if (Objects.isNull(timestamp) ) {
            throw new IllegalArgumentException(Constants.NO_TIMESTAMP);
        }

        try {
            DateTimeFormatter.ISO_ZONED_DATE_TIME.parse(timestamp);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Wrong format for timestamp, " +
                    "shall be ISO_ZONED_DATE_TIME");
        }
    }
}

