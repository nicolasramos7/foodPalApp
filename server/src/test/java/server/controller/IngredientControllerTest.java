package server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IngredientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void postIngredients_returns201_andBody() throws Exception {
        IngredientDTO request = new IngredientDTO(0, "Milk", 3.0, 2.0, 5.0);

        mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Milk"));
    }

    @Test
    void getIngredientUsage_returnsUsageInfo() throws Exception {
        // First create an ingredient
        IngredientDTO ingredient = new IngredientDTO(0, "TestIngredient", 10.0, 5.0, 20.0);
        String createResponse = mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ingredient)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        IngredientDTO created = objectMapper.readValue(createResponse, IngredientDTO.class);

        // Get usage info
        mockMvc.perform(get("/ingredients/" + created.getId() + "/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientId").value(created.getId()))
                .andExpect(jsonPath("$.ingredientName").value("TestIngredient"))
                .andExpect(jsonPath("$.recipeCount").exists())
                .andExpect(jsonPath("$.recipeNames").isArray());
    }

    @Test
    void getIngredientUsage_notFound_returns404() throws Exception {
        mockMvc.perform(get("/ingredients/99999/usage"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteIngredient_returnsNoContent() throws Exception {
        // First create an ingredient
        IngredientDTO ingredient = new IngredientDTO(0, "ToDelete", 1.0, 1.0, 1.0);
        String createResponse = mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ingredient)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        IngredientDTO created = objectMapper.readValue(createResponse, IngredientDTO.class);

        // Delete it
        mockMvc.perform(delete("/ingredients/" + created.getId()))
                .andExpect(status().isNoContent());

        // Verify it's gone
        mockMvc.perform(get("/ingredients/" + created.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteIngredient_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/ingredients/99999"))
                .andExpect(status().isNotFound());
    }
}