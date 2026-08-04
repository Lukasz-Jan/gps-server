package com.gps.shared.messages.response.dto;

public record ResponseDto(Outcome outcome,
                          String address,
                          String timestamp,
                          String msg) {
}
