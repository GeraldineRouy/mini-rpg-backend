package fr.esgi.rpgapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.rpgapi.dto.CharacterCreateRequest;
import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.service.CharacterService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = fr.esgi.rpgapi.controller.CharacterController.class)
class CharacterControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    CharacterService characterService;

    @Test
    @DisplayName("POST /character should create and return 201 with body")
    void post_create_success() throws Exception {
        CharacterCreateRequest req = new CharacterCreateRequest("Alice", 7, 7, 4);
        Character created = new Character(7, 7, 4);
        created.setName("Alice");
        when(characterService.createCharacter(any(CharacterCreateRequest.class))).thenReturn(created);

        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Alice")))
                .andExpect(jsonPath("$.healthPoints", is(7)))
                .andExpect(jsonPath("$.strengthPoints", is(7)))
                .andExpect(jsonPath("$.armorPoints", is(4)))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    @DisplayName("POST /character should map service validation error to 400 with message")
    void post_create_validationError() throws Exception {
        when(characterService.createCharacter(any(CharacterCreateRequest.class)))
                .thenThrow(new IllegalArgumentException("Bad input"));

        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"healthPoints\":5,\"strengthPoints\":5,\"armorPoints\":5}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Bad input")));
    }

    @Test
    @DisplayName("GET /character should return 404 when no character")
    void get_notFound() throws Exception {
        when(characterService.getCurrent()).thenReturn(null);
        mockMvc.perform(get("/character"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("No character created yet")));
    }

    @Test
    @DisplayName("GET /character should return 200 with character JSON")
    void get_ok() throws Exception {
        Character c = new Character(9, 6, 3);
        when(characterService.getCurrent()).thenReturn(c);

        mockMvc.perform(get("/character"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthPoints", is(9)))
                .andExpect(jsonPath("$.strengthPoints", is(6)))
                .andExpect(jsonPath("$.armorPoints", is(3)));
    }
}
