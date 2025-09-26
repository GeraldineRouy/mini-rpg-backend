package fr.esgi.rpgapi.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("End-to-end: create character, create event, choose option, then create next event")
    void e2e_basicEventFlow() throws Exception {
        // Create character
        String body = "{\"name\":\"Babar\",\"healthPoints\":8,\"strengthPoints\":8,\"armorPoints\":2}";
        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        // Turn is 0 initially via GET /character
        mockMvc.perform(get("/character"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turn").value(0));

        // Create event -> turn becomes 1, event open and has a valid type/level
        mockMvc.perform(put("/event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turn").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.type", anyOf(is("CHEST"), is("ENEMY"), is("THIEF"))))
                .andExpect(jsonPath("$.level", anyOf(nullValue(), allOf(greaterThanOrEqualTo(1), lessThanOrEqualTo(10)))));

        // Choosing option 1 closes the event
        mockMvc.perform(post("/event/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        // Next PUT /event creates a new event on turn 2 with valid type/level
        mockMvc.perform(put("/event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turn").value(2))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.type", anyOf(is("CHEST"), is("ENEMY"), is("THIEF"))))
                .andExpect(jsonPath("$.level", anyOf(nullValue(), allOf(greaterThanOrEqualTo(1), lessThanOrEqualTo(10)))));
    }
}
