package com.clone.amazon.util;

import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class SnowflakeIdGenerator {

    // Custom Epoch (e.g., Jan 1, 2024). 
    // Once deployed, NEVER change this, or you will generate duplicate IDs.
    private static final long CUSTOM_EPOCH = 1704067200000L; 

    private static final long NODE_ID_BITS = 10L;
    private static final long SEQUENCE_BITS = 12L;

    private static final long MAX_NODE_ID = ~(-1L << NODE_ID_BITS);
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

    private static final long NODE_ID_SHIFT = SEQUENCE_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + NODE_ID_BITS;

    private final long nodeId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    public SnowflakeIdGenerator() {
        // In a real distributed system, you would read this from environment variables
        // so every server gets a unique ID (0 to 1023). For now, we hardcode to 1.
        this.nodeId = 1L; 
        if (nodeId > MAX_NODE_ID || nodeId < 0) {
            throw new IllegalArgumentException(String.format("Node ID can't be greater than %d or less than 0", MAX_NODE_ID));
        }
    }

    // Synchronized ensures thread-safety. $O(1)$ time complexity.
    public synchronized long nextId() {
        long currentTimestamp = timestamp();

        if (currentTimestamp < lastTimestamp) {
            throw new IllegalStateException("Clock moved backwards. Refusing to generate id.");
        }

        if (currentTimestamp == lastTimestamp) {
            // Same millisecond, increment sequence
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
                // Sequence exhausted (4096 ids in 1ms), wait for next millisecond
                currentTimestamp = waitNextMillis(currentTimestamp);
            }
        } else {
            // New millisecond, reset sequence to 0
            sequence = 0L;
        }

        lastTimestamp = currentTimestamp;

        // Bitwise OR (|) and Shift (<<) to pack the bits together
        return ((currentTimestamp - CUSTOM_EPOCH) << TIMESTAMP_SHIFT)
                | (nodeId << NODE_ID_SHIFT)
                | sequence;
    }

    private long timestamp() {
        return Instant.now().toEpochMilli();
    }

    private long waitNextMillis(long currentTimestamp) {
        while (currentTimestamp == lastTimestamp) {
            currentTimestamp = timestamp();
        }
        return currentTimestamp;
    }
}