package com.gps.shared.devices.transmit;

import java.net.http.HttpResponse;
import java.util.concurrent.*;

public abstract class Ack implements Runnable {

    protected final CompletableFuture<HttpResponse<String>> currentResponse;
    protected final StringSubscriber flowSubscriber;

    public Ack(CompletableFuture<HttpResponse<String>> currentResponse, StringSubscriber flowSubscriber) {
        this.currentResponse = currentResponse;
        this.flowSubscriber = flowSubscriber;
    }
}
