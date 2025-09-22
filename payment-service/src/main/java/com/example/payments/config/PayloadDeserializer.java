package com.example.payments.config;


import java.util.Map;

import org.apache.kafka.common.serialization.Deserializer;

import com.example.payments.models.Payload;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PayloadDeserializer implements Deserializer<Payload> {

    private final ObjectMapper mapper;

    public PayloadDeserializer() {
        this.mapper = new ObjectMapper();
    }

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        // nothing to configure
    }

    @Override
    public Payload deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            JsonNode root = mapper.readTree(data);

            String payloadJson = "";

            // for integration test
            if(null == root.get("payload")) {
                payloadJson = new String(data);
            }
            else {
                payloadJson = root.get("payload").asText();
            }

            return mapper.readValue(payloadJson, Payload.class);

        } catch (Exception e) {
            throw new RuntimeException("Error deserializing Payload", e);
        }
    }

    @Override
    public void close() {
    }
}