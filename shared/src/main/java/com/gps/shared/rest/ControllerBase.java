package com.gps.shared.rest;

import com.gps.shared.Constants;
import com.gps.shared.messages.request.Message;
import com.gps.shared.messages.response.dto.Outcome;
import com.gps.shared.messages.response.dto.ResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.ZonedDateTime;
import java.util.concurrent.BlockingQueue;

public class ControllerBase {

    private static final Logger logger = LoggerFactory.getLogger(ControllerBase.class);
    private final BlockingQueue<String> requestQueue;

    public ControllerBase(BlockingQueue<String> requestQueue) {
        this.requestQueue = requestQueue;
    }

    protected ResponseEntity<ResponseDto> processMessage(String json, Message message) {
        boolean added = requestQueue.offer(json);
        if (added) {
            return new ResponseEntity<>(createResponse(message, Outcome.RECEIVED), HttpStatus.OK);
        } else {
            if (logger.isDebugEnabled()) {
                logger.warn("Return too many requests for {} ", message.macAddress());
            }
            return new ResponseEntity<>(createResponse(message, Outcome.TOO_MANY_REQUESTS),
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    private ResponseDto createResponse(Message positionDto, Outcome outcome) {
        String timestamp = Constants.ISO_FORMATTER.format(ZonedDateTime.now(Constants.WARSAW_ZONE));
        return new ResponseDto(outcome, positionDto.macAddress(),
                timestamp, null);
    }

}
