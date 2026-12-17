package com.hospital.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Captures runtime polymorphic dispatch & method overloading events for diagnostic inspection.
 */
public class PolymorphicDispatchLog {
    private final String timestamp;
    private final String referenceType;
    private final String runtimeClass;
    private final String methodSignature;
    private final String outcome;

    public PolymorphicDispatchLog(
            String referenceType,
            String runtimeClass,
            String methodSignature,
            String outcome
    ) {
        this.timestamp = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        this.referenceType = referenceType;
        this.runtimeClass = runtimeClass;
        this.methodSignature = methodSignature;
        this.outcome = outcome;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public String getRuntimeClass() {
        return runtimeClass;
    }

    public String getMethodSignature() {
        return methodSignature;
    }

    public String getOutcome() {
        return outcome;
    }

    public String formatLine() {
        return String.format("[%s] %s -> %s.%s => %s",
                timestamp, referenceType, runtimeClass, methodSignature, outcome);
    }
}
