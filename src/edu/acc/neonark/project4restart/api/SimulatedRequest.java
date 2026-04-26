package edu.acc.neonark.project4restart.api;

// ============================================================
// Model    : SimulatedRequest.java
// Description: Immutable data carrier for one simulated CLI
//              request. Stores the action summary, required
//              inputs, validation notes, HTTP contract details,
//              JSON payload, and simulated result text.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SimulatedRequest {
    private final String action;
    private final List<String> inputsRequired;
    private final List<String> validations;
    private final String method;
    private final String endpoint;
    private final String briefDescription;
    private final String payloadJson;
    private final String result;

    // --------------------------------------------------------
    // Constructor: Copy the request data into immutable fields
    // --------------------------------------------------------
    public SimulatedRequest(String action,
                            List<String> inputsRequired,
                            List<String> validations,
                            String method,
                            String endpoint,
                            String briefDescription,
                            String payloadJson,
                            String result) {
        this.action = action;
        this.inputsRequired = Collections.unmodifiableList(new ArrayList<String>(inputsRequired));
        this.validations = Collections.unmodifiableList(new ArrayList<String>(validations));
        this.method = method;
        this.endpoint = endpoint;
        this.briefDescription = briefDescription;
        this.payloadJson = payloadJson;
        this.result = result;
    }

    // --------------------------------------------------------
    // GETTERS: Expose the read-only request summary to the UI
    // --------------------------------------------------------
    public String getAction() {
        return action;
    }

    public List<String> getInputsRequired() {
        return inputsRequired;
    }

    public List<String> getValidations() {
        return validations;
    }

    public String getMethod() {
        return method;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getBriefDescription() {
        return briefDescription;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public String getResult() {
        return result;
    }
}
