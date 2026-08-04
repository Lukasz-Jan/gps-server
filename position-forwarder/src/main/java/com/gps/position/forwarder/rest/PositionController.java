package com.gps.position.forwarder.rest;

import com.gps.shared.forwarders.QueueProvider;
import com.gps.shared.messages.request.dto.PositionDto;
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
public class PositionController extends ControllerBase {

    private static final Logger logger = LoggerFactory.getLogger(PositionController.class);
    private final Utils msgUtils;

    public PositionController(QueueProvider provider, Utils msgUtils) {
        super(provider.getQueue());
        this.msgUtils = msgUtils;
    }

    @PostMapping(value = "position", consumes = "application/json")
    public ResponseEntity<ResponseDto> addPosition(@RequestBody PositionDto positionDto) {

        logger.debug("positionMessage: \n{}", positionDto);
        String json = msgUtils.serializeMessage(positionDto);
        logger.info("positionMessage: \n{}", json);
        return processMessage(json, positionDto);
    }
}
