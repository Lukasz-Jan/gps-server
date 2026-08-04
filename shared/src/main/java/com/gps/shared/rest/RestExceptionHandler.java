package com.gps.shared.rest;

import com.gps.shared.Constants;
import com.gps.shared.messages.response.dto.Outcome;
import com.gps.shared.messages.response.dto.ResponseDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.time.ZonedDateTime;

public abstract class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        logger.error("HttpMessageNotReadableException while receiving", ex);
        ResponseDto responseDto = new ResponseDto(
                Outcome.REQUEST_PARSE_ERROR,
                null,
                Constants.ISO_FORMATTER.format(ZonedDateTime.now(Constants.WARSAW_ZONE)),
                getMessage());
        return new ResponseEntity<>(responseDto, HttpStatus.valueOf(status.value()));
    }

    protected abstract String getMessage();
}
