package com.gps.register.forwarder.rest;

import com.gps.shared.Constants;
import com.gps.shared.rest.RestExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class RestExceptionHandlerExt  extends RestExceptionHandler {

    @Override
    protected String getMessage() {
        return Constants.UNPARSABLE_REGISTRATION;
    }
}
