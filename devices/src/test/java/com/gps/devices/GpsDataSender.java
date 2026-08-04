package com.gps.devices;

import com.gps.shared.Constants;
import com.gps.shared.devices.transmit.AsyncFetcher;
import com.gps.shared.devices.transmit.FetchMode;
import com.gps.shared.devices.transmit.MessageType;
import com.gps.shared.devices.transmit.Sender;
import com.gps.shared.message.factory.EndpointsMode;
import com.gps.shared.message.factory.PositionMessageFactory;
import com.gps.shared.message.factory.RegistrationMessageFactory;
import com.gps.shared.message.factory.exceptions.NoMacAddress;
import com.gps.shared.request.RequestProvider;
import com.gps.shared.request.factory.Request;
import org.awaitility.Awaitility;
import org.hamcrest.Matchers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.net.URISyntaxException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class GpsDataSender {

    private static final Logger logger = LoggerFactory.getLogger(GpsDataSender.class);

    private static final RequestProvider requestProvider = new RequestProvider();

    private final Sender sender = new Sender();

    private static final double REGISTRATION_FACTOR = 0.7;

    private final MongoTemplate dbClient;

    public GpsDataSender(MongoTemplate dbClient) {
        this.dbClient = dbClient;
    }


    public void sendRegisterAndItsPositions(int positionsQuantity, EndpointsMode sendMode) throws ExecutionException,
            InterruptedException {

        HttpRequest registrationRequest = requestProvider
                .createRequest(Constants.FIXED_MAC, MediaType.APPLICATION_JSON,
                        Constants.REGISTER_ENDPOINT, new RegistrationMessageFactory());

        PositionMessageFactory positionFactory = selectPositionMessageFactory(sendMode);

        List<HttpRequest> positionsRequests = requestProvider.createHttpRequests(Constants.FIXED_MAC,
                MediaType.APPLICATION_JSON, positionsQuantity,
                positionFactory);

        sender.send(registrationRequest);

        sender.sendHttpRequests(positionsRequests, MessageType.POSITION);
    }

    private PositionMessageFactory selectPositionMessageFactory(EndpointsMode mode) {
        if (mode.equals(EndpointsMode.LOCALY)) {
            return new PositionMessageFactory(EndpointsMode.LOCALY);
        }
        return new PositionMessageFactory();
    }

    public void sendRegisterAndItsPositions(
            int devicesQuantity, int positionsQuantityPerDevice,
            int timeToCommitInitialRegistrations, int registrationsPollInterval,
            EndpointsMode endpointsMode) throws NoMacAddress {

        long initialRegistrationsQuantity = (long) (REGISTRATION_FACTOR * devicesQuantity);

        List<Request> registrationRequests = requestProvider
                .createRequests(MediaType.APPLICATION_JSON, devicesQuantity, new RegistrationMessageFactory());

        sender.sendRequest(registrationRequests, MessageType.REGISTRATION);

        logger.info("Registrations sent.");

        Awaitility.await()
                .atMost(Duration.ofSeconds(timeToCommitInitialRegistrations))
                .pollInterval(Duration.ofSeconds(registrationsPollInterval))
                .until(
                        new AsyncFetcher<>(dbClient, FetchMode.DEVICES, positionsQuantityPerDevice),
                        Matchers.greaterThanOrEqualTo(initialRegistrationsQuantity)
                );

        logger.info("Initial registrations committed, sending positions...");

        for (String address : requestProvider.fetchAdresses(registrationRequests)) {

            List<HttpRequest> positionRequests =
                    requestProvider.createHttpRequests(address, MediaType.APPLICATION_JSON,
                            positionsQuantityPerDevice, new PositionMessageFactory(endpointsMode));
            sender.sendHttpRequests(positionRequests, MessageType.POSITION);
        }

        sender.closeExecutors();
    }

    public void sendPositions(int no, String address, String endPoint) throws URISyntaxException, ExecutionException,
            InterruptedException {
        for (int i = 0; i < no; i++) {
            HttpRequest positionsRequest = requestProvider.createPositionRequest(address, endPoint);
            sender.send(positionsRequest);
        }
    }

    public void sendEmptyPositions(int quantity) throws URISyntaxException, ExecutionException,
            InterruptedException {

        for (int i = 0; i < quantity; i++) {
            HttpRequest positionsRequests = requestProvider.createEmptyRequest();
            sender.send(positionsRequests);
        }
    }

    public void sendRegistrationWithWrongBody(int quantity) throws URISyntaxException, ExecutionException,
            InterruptedException, TimeoutException {

        for (int i = 0; i < quantity; i++) {
            HttpRequest registrationRequest = requestProvider.createRegistrationWithBadBody("Hello");
            int status = sender.sendAndGetStatus(registrationRequest);
            assertEquals(HttpStatus.BAD_REQUEST.value(), status);
        }
    }

    public int sendRegistrationWithNullAddress() throws ExecutionException,
            InterruptedException, TimeoutException {
        HttpRequest registrationRequest = requestProvider.createRegistrationRequestWithNullAddress();
        return sender.sendAndGetStatus(registrationRequest);
    }

    public HttpResponse<String> sendRegistrationForNullAddress() throws ExecutionException,
            InterruptedException, TimeoutException {

        HttpRequest registrationRequest = requestProvider.createRegistrationRequestWithNullAddress();

        return sender.sendAndGetResponse(registrationRequest);
    }

    public void sendRegistration(int quantity) throws ExecutionException,
            InterruptedException, TimeoutException {

        List<Request> requests = requestProvider.createRequests(MediaType.APPLICATION_JSON, quantity,
                new RegistrationMessageFactory());

        for (int i = 0; i < quantity; i++) {
            int status = sender.sendAndGetStatus(requests.get(0).httpRequest());
            assertEquals(HttpStatus.OK.value(), status);
        }
    }
}
