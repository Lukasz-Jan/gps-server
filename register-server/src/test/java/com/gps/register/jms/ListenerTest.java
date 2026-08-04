package com.gps.register.jms;

import com.gps.shared.Constants;
import com.gps.shared.devices.transmit.AsyncFetcher;
import com.gps.shared.devices.transmit.FetchMode;
import com.gps.shared.documents.Account;
import com.gps.shared.message.factory.RegistrationMessageFactory;
import com.gps.shared.message.factory.fixtures.UnvalidatedRegistrationDto;
import com.gps.shared.messages.Message;
import com.gps.shared.messages.utils.Utils;
import com.mongodb.ConnectionString;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.jms.core.JmsTemplate;

import java.time.Duration;
import java.util.stream.LongStream;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ListenerTest {

    private static final Logger logger = LoggerFactory.getLogger(ListenerTest.class);

    private final RegistrationMessageFactory registrationMessageFactory = new RegistrationMessageFactory();
    @Autowired
    private MongoTemplate mongoTemplateClient;
    @Autowired
    private Utils msgUtils;
    @Autowired
    private ConnectionString connectionString;

    private final String registerQueueName;
    private final long originReceiveTimeout;
    private JmsTemplate jms;



    @BeforeAll
    void beforeAll(@Value("${spring.activemq.broker-url}") String jmsBrokerUrl,
            @Value("${mongoConnUrl}") String mongoDbUrl) {
        assertEquals("registerQueue", registerQueueName);
        assertInstanceOf(ActiveMQConnectionFactory.class, jms.getConnectionFactory());
        var acf = (ActiveMQConnectionFactory) jms.getConnectionFactory();
        assertEquals(jmsBrokerUrl,
                acf.getBrokerURL());
        assertEquals(mongoDbUrl, connectionString.getConnectionString());
    }

    @BeforeEach
    void beforeEach() {
        drainQueue(registerQueueName);
        try {
            mongoTemplateClient.remove(new Query(), Constants.GPS_DATA_COLLECTION);
        } catch (Exception e) {
            fail("no database connection", e);
        }
        drainQueue(registerQueueName);
    }

    @Autowired
    public ListenerTest(
            @Value("${registerQueue}") String registerQueue,
            JmsTemplate jms) {
        this.jms = jms;
        this.registerQueueName = registerQueue;
        originReceiveTimeout = jms.getReceiveTimeout();
    }

    private void drainQueue(String queueName) {
        jms.setReceiveTimeout(200);
        try {
            while (jms.receive(queueName) != null) {
                // drain queue before each test
            }
        } finally {
            jms.setReceiveTimeout(originReceiveTimeout);
        }
    }

    @Test
    void send_random_registrations_x_times() {
        long quantity = 3;
        sendRegistrations(quantity);
        awaitDeviceCount(quantity);
    }

    @Test
    void send_registration_updates() {
        int updateQuantity = 3;
        String address = "ab:bb:aa:01:02:03";
        createRegistrationAndSend(address);
        UnvalidatedRegistrationDto lastDto = updateRegistration(address, updateQuantity);
        awaitForLastUpdate(lastDto);
    }

    @Test
    void send_same_register_x_times() {
        long confirmedRegistrations = 1;
        int regQuantity = 10;
        String registration = createRegistration("ab:bb:aa:01:01:01");

        LongStream.rangeClosed(1, regQuantity).forEach(i -> {
                    convertAndSendViaJms(registerQueueName, registration);
                }
        );
        awaitDeviceCount(confirmedRegistrations);
    }

    private void sendRegistrations(long registrationsQuantity) {
        LongStream.rangeClosed(1, registrationsQuantity).forEach(
                i -> {
                    Message registerMessage = registrationMessageFactory.createRandomMessage();
                    String registerJson = msgUtils.serializeMessage(registerMessage);
                    convertAndSendViaJms(registerQueueName, registerJson);
                });
    }

    private String createRegistration(String address) {
        UnvalidatedRegistrationDto registerMsg = registrationMessageFactory.createRandomRegisterMessage(address);
        return msgUtils.serializeMessage(registerMsg);
    }

    private void createRegistrationAndSend(String address) {
        String registration = createRegistration(address);
        convertAndSendViaJms(registerQueueName, registration);
    }

    private UnvalidatedRegistrationDto updateRegistration(String address, int updateTimes) {
        for (int i = 0; i < (updateTimes - 1); i++) {
            String registration = createRegistration(address);
            convertAndSendViaJms(registerQueueName, registration);
        }
        UnvalidatedRegistrationDto lastRegisterMessageDto =
                registrationMessageFactory.createRandomRegisterMessage(address);
        String lastRegistrationMessage = msgUtils.serializeMessage(lastRegisterMessageDto);
        convertAndSendViaJms(registerQueueName, lastRegistrationMessage);
        return lastRegisterMessageDto;
    }

    private void convertAndSendViaJms(String queName, String json) {
        try {
            jms.convertAndSend(queName, json);
        } catch (Exception e) {
            fail("jms send fail,  no connection to gps server", e);
        }
    }

    private void awaitDeviceCount(long expectedQuantity) {
        await()
                .atMost(Duration.ofSeconds(10))
                .with()
                .pollInterval(Duration.ofMillis(500))
                .until(
                        new AsyncFetcher<>(mongoTemplateClient, FetchMode.DEVICES),
                        equalTo(expectedQuantity)
                );
    }

    private void awaitForLastUpdate(UnvalidatedRegistrationDto lastDto) {
        await()
                .atMost(Duration.ofSeconds(10))
                .with()
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(
                        () -> {
                            Account account =
                                    mongoTemplateClient
                                            .findOne(
                                                    Query
                                                            .query(Criteria
                                                                    .where("macAddress")
                                                                    .is(lastDto.macAddress())),
                                                    Account.class);
                            assertNotNull(account);
                            assertEquals(lastDto.brand(), account.brand());
                            assertEquals(lastDto.owner(), account.owner());
                            assertEquals(lastDto.deviceType(), account.deviceType());
                        }


                );
    }
}