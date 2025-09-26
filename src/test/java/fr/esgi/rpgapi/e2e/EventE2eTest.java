package fr.esgi.rpgapi.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.rpgapi.dto.CharacterCreateRequest;
import fr.esgi.rpgapi.service.RandomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventE2eTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RandomService randomService;

    @Test
    @DisplayName("E2E: create character -> chest event -> choice1 applies item effect and closes event")
    void e2e_chest_flow() throws Exception {
        // Create character
        CharacterCreateRequest req = new CharacterCreateRequest("Alice", 8, 8, 2);
        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.healthPoints", is(8)))
                .andExpect(jsonPath("$.strengthPoints", is(8)))
                .andExpect(jsonPath("$.armorPoints", is(2)));

        // Event type = CHEST
        when(randomService.newRandom(3)).thenReturn(1);
        mockMvc.perform(put("/event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type", is("CHEST")))
                .andExpect(jsonPath("$.status", is("OPEN")))
                .andExpect(jsonPath("$.turn", is(1)));

        // Chest item = weapon decoration (4)
        when(randomService.newRandom(7)).thenReturn(4);
        mockMvc.perform(post("/event/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CLOSED")));

        // Character should have sp increased and an item present
        mockMvc.perform(get("/character"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.strengthPoints", is(9)))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    @DisplayName("E2E: enemy flee applies damage using random(level) - ap")
    void e2e_enemy_flee_flow() throws Exception {
        // Create character
        CharacterCreateRequest req = new CharacterCreateRequest("Alice", 10, 7, 1);
        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        // Event type ENEMY, level=6
        when(randomService.newRandom(3)).thenReturn(2);
        when(randomService.newRandom(10)).thenReturn(6);
        mockMvc.perform(put("/event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type", is("ENEMY")))
                .andExpect(jsonPath("$.level", is(6)));

        // flee: enemyAttack=random(6)=2 -> damage=max(0,2-1)=1
        when(randomService.newRandom(6)).thenReturn(2);
        mockMvc.perform(post("/event/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CLOSED")));

        // Character hp decreased
        mockMvc.perform(get("/character"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.healthPoints", is(9)));
    }
}
