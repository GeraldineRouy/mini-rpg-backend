package fr.esgi.rpgapi.controller;

import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.service.EventService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(controllers = fr.esgi.rpgapi.controller.EventController.class)
class EventControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EventService eventService;

    @Test
    @DisplayName("PUT /event returns current or created event")
    void createNewEvent() throws Exception {
        Event event = new Event(1);
        when(eventService.putEvent()).thenReturn(event);

        mockMvc.perform(put("/event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turn", is(1)))
                .andExpect(jsonPath("$.status", is("OPEN")));
    }

    @Test
    @DisplayName("PUT /event -> 400 when IllegalStateException")
    void putEvent_illegalState_returns400() throws Exception {
        when(eventService.putEvent()).thenThrow(new IllegalStateException("No character created yet"));

        mockMvc.perform(put("/event"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("No character created yet"));
    }

    @Test
    @DisplayName("POST /event/1 closes event")
    void chooseFirstOptionToCloseEvent() throws Exception {
        Event event = new Event(2);
        event.setStatus(Event.Status.CLOSED);
        when(eventService.choose(1)).thenReturn(event);

        mockMvc.perform(post("/event/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turn", is(2)))
                .andExpect(jsonPath("$.status", is("CLOSED")));
    }

    @Test
    @DisplayName("POST /event/{choice} -> 400 when IllegalArgumentException")
    void choose_illegalArgument_returns400() throws Exception {
        when(eventService.choose(3)).thenThrow(new IllegalArgumentException("Only choices 1 or 2 are allowed"));

        mockMvc.perform(post("/event/3"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Only choices 1 or 2 are allowed"));
    }

    @Test
    @DisplayName("POST /event/{choice} -> 400 when IllegalStateException")
    void choose_illegalState_returns400() throws Exception {
        when(eventService.choose(1)).thenThrow(new IllegalStateException("No open event to choose on"));

        mockMvc.perform(post("/event/1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("No open event to choose on"));
    }
}
