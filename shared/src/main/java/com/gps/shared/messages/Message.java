package com.gps.shared.messages;

import java.io.Serializable;

public interface Message extends Serializable {
    String macAddress();
}
