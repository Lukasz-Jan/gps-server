package com.gps.shared.forwarders;

import com.gps.shared.Constants;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

@Service
public class QueueProvider  {

    protected final BlockingDeque<String> queue =
            new LinkedBlockingDeque<>(Constants.MAX_SRV_CAPACITY + 1_000);
    public BlockingDeque<String> getQueue() {
        return queue;
    }
}