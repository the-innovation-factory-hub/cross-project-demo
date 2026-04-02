package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldHaveExactlyTwoValues() {
        Priority[] values = Priority.values();
        assertEquals(2, values.length);
        assertEquals(Priority.HIGH, values[0]);
        assertEquals(Priority.LOW, values[1]);
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        String json = objectMapper.writeValueAsString(Priority.HIGH);
        assertEquals("\"HIGH\"", json);
    }

    @Test
    void shouldDeserializeFromJson() throws Exception {
        Priority priority = objectMapper.readValue("\"LOW\"", Priority.class);
        assertEquals(Priority.LOW, priority);
    }
}
