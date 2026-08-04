package com.gps.shared;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Constants {
    private Constants() {}

    public static final String FIXED_MAC = "ab:cd:ef:01:02:03";
    public static final String REGISTER_ENDPOINT = "http://localhost:8090/gps/register";
    public static final String POSITION_ENDPOINT = "http://localhost:9000/gps/position";
    public static final String POSITION_ENDPOINT_2 = "http://localhost:9002/gps/position";
    public static final String BROKER_URL = "tcp://localhost:61616";
    public static final String POSITION_QUE = "positionQueue";
    public static final String REGISTER_QUE_NAME = "registerQueue";
    public static final String CONNECTION_MONGO = "mongodb://localhost:27017/test";
    public static final String GPS_DATA_COLLECTION = "gpsAccounts";
    public static final String WARSAW_TIME = "Europe/Warsaw";
    public static final int MAX_SRV_CAPACITY = 4_000_000;
    public static final int REGISTER_TIMEOUT = 10;
    public static final int HTTP_SEND_TIMEOUT = 10;
    public static final String CONTENT_TYPE = "Content-Type";
    public static final String NO_OWNER_IN_MSG = "device owner not defined";
    public static final String TEXT_PLAIN = "text/plain;charset=UTF-8";
    public static final String APP_JSON = "application/json";
    public static final String ACCEPT_HEADER = "Accept";
    // invalid payload contract
    public static final String UNPARSED_SENTINEL = "JSON_UNPARSED";
    public static final String DATABASE_NAME = "test";
    public static final String POSITIONS_LIST = "positions";
    public static final int MAX_POSITIONS = 1000;
    public static final String NOT_DEFINED_ADDRESS = "mac address not defined";
    public static final String NO_TIMESTAMP = "no timestamp";
    public static final String UNPARSABLE_POSITION = "position message not parsable";
    public static final String UNPARSABLE_REGISTRATION = "registration message not parsable";
    public static final ZoneId WARSAW_ZONE = ZoneId.of(Constants.WARSAW_TIME);
    public static final  DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_ZONED_DATE_TIME;

}
