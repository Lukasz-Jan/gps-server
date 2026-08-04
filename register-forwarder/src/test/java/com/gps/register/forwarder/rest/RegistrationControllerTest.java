package com.gps.register.forwarder.rest;

import com.gps.register.forwarder.rest.fixtures.UnvalidatedRegistrationDto;
import com.gps.shared.Constants;
import com.gps.shared.forwarders.QueueProvider;
import com.gps.shared.messages.DeviceType;
import com.gps.shared.messages.request.dto.RegistrationDto;
import com.gps.shared.messages.response.dto.Outcome;
import com.gps.shared.messages.response.dto.ResponseDto;
import com.gps.shared.messages.utils.Utils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.io.UnsupportedEncodingException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(RegistrationController.class)
@Import({RestExceptionHandlerExt.class, RegistrationControllerTest.TestConfig.class})
class RegistrationControllerTest {

    private final Utils utils = new Utils();
    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class TestConfig {
        @Bean
        QueueProvider queueProvider() {
            return new QueueProvider();
        }
        @Bean Utils utils() { return new Utils(); }
    }

    @Test
    void correct_registration_message() throws Exception {

        RegistrationDto registrationDto = new RegistrationDto(
                Constants.FIXED_MAC, "Samsung", "Mark", DeviceType.MOBILE_PHONE);
        String json = utils.serializeMessage(registrationDto);

        ResultActions resultActions = sendMessage(json);
        int status = resultActions.andReturn().getResponse().getStatus();
        assertEquals(HttpStatus.OK.value(), status);

        String responseJson = resultActions.andReturn().getResponse().getContentAsString();
        Optional<ResponseDto> respContentOpt = utils.deserialize(responseJson, ResponseDto.class);

        assertFalse(respContentOpt.isEmpty());
        ResponseDto responseDto = respContentOpt.get();

        assertEquals(Constants.FIXED_MAC, responseDto.address());
        assertEquals(Outcome.RECEIVED, responseDto.outcome());
    }

    @Test
    void empty_address_in_registration_message() throws Exception {

        String json = createSentJson(
                "", "apple phone",
                "Kowalski", DeviceType.SMART_WATCH
        );
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    @Test
    void null_address_in_registration_message() throws Exception {
        String json = createSentJson(
                null, "apple phone",
                "Kowalski", DeviceType.SMART_WATCH
        );
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    @Test
    void null_owner_in_registration_message() throws Exception {
        String json = createSentJson(
                Constants.FIXED_MAC, "apple phone",
                null, DeviceType.SMART_WATCH);
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    @Test
    void empty_owner_in_registration_message() throws Exception {

        String json = createSentJson(
                Constants.FIXED_MAC, "apple phone",
                "", DeviceType.SMART_WATCH);
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    @Test
    void incomplete_registration_message() throws Exception {
        String json = """
                {
                    "brand": "Nokia"
                }
                """;
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    @Test
    void malformed_json() throws Exception {
        String json = """
                {
                    "macAddress" : "aa:ff:ff:ff:ff:ff"
                    "brand": "Nokia"
                    "owner": "Twain"                
                    "deviceType": "MOBILE_PHONE"    
                """;
        ResultActions resultActions = sendMessage(json);
        assertBadRequestParseError(resultActions);
    }

    private String createSentJson(
            String address, String brand,
            String owner, DeviceType deviceType) {
        UnvalidatedRegistrationDto unvalidatedRegistrationDto = new UnvalidatedRegistrationDto(
                address, brand, owner, deviceType);
        return utils.serializeMessage(unvalidatedRegistrationDto);
    }

    private ResultActions sendMessage(String json) throws Exception {
        return mockMvc
                .perform(
                        post("/gps/register")
                                .contentType(APPLICATION_JSON)
                                .accept(APPLICATION_JSON)
                                .content(json)
                );
    }

    private void assertBadRequestParseError(ResultActions resultActions) throws UnsupportedEncodingException {

        int status = resultActions.andReturn().getResponse().getStatus();
        assertEquals(HttpStatus.BAD_REQUEST.value(), status);
        assertInstanceOf(HttpMessageNotReadableException.class, resultActions.andReturn().getResolvedException());
        String responseJson = resultActions.andReturn().getResponse().getContentAsString();
        Optional<ResponseDto> respContentOpt = utils.deserialize(responseJson, ResponseDto.class);
        respContentOpt.ifPresentOrElse(responseDto -> {
                    assertNull(responseDto.address());
                    assertEquals(Outcome.REQUEST_PARSE_ERROR, responseDto.outcome());
                    assertEquals(Constants.UNPARSABLE_REGISTRATION, responseDto.msg());
                }
                ,
                () -> fail("no response")
        );
    }
}
