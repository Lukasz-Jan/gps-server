package com.gps.register.forwarder.rest;

import com.gps.shared.forwarders.QueueProvider;
import com.gps.shared.messages.request.dto.RegistrationDto;
import com.gps.shared.messages.response.dto.ResponseDto;
import com.gps.shared.messages.utils.Utils;
import com.gps.shared.rest.ControllerBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("gps")
public class RegistrationController extends ControllerBase {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);
    private final Utils msgUtils;

    public RegistrationController(QueueProvider provider, Utils msgUtils) {
        super(provider.getQueue());
        this.msgUtils = msgUtils;
    }

    @PostMapping(value = "register", consumes = "application/json")
    public ResponseEntity<ResponseDto> register(@RequestBody RegistrationDto registrationDto) {

        logger.info("registerMessage: \n{}", registrationDto);
        String json = msgUtils.serializeMessage(registrationDto);
        logger.info("json: \n{}", json);
        return processMessage(json, registrationDto);
    }
}
