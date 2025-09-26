package fr.esgi.rpgapi.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CharacterCreationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /character creates character when total=18 and ranges valid")
    void createCharacter_success() throws Exception {
        String body = "{" +
                "\"name\":\"Alice\",\"healthPoints\":8,\"strengthPoints\":8,\"armorPoints\":2}";
        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.healthPoints").value(8))
                .andExpect(jsonPath("$.strengthPoints").value(8))
                .andExpect(jsonPath("$.armorPoints").value(2));
    }

    @Test
    @DisplayName("POST /character returns 400 when total != 18")
    void createCharacter_badRequest_total() throws Exception {
        String body = "{" +
                "\"name\":\"Alice\",\"healthPoints\":10,\"strengthPoints\":5,\"armorPoints\":2}"; // total 17
        mockMvc.perform(post("/character")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
