package com.gps.position.forwarder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication(scanBasePackages = {"com.gps.position.forwarder",
        "com.gps.shared.rest", "com.gps.shared.messages.utils", "com.gps.shared.forwarders"})
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        ConfigurableApplicationContext appCtx = SpringApplication.run(Main.class, args);
        appCtx.registerShutdownHook();
        logger.info("Position forwarder started");
    }

}
