package de.yannick.demoApp;

import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void test() throws Exception {
        // Step 1: Create a new todo item
        String newTodoJson = """
                {
                    "task": "Write integration test",
                    "completed": false
                }
                """;

        // Perform POST request to create a todo
        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newTodoJson))
                .andExpect(status().isCreated())  // Status check
                .andReturn();  // Return the MvcResult for further checks

        // Get the response content as String (the entire response body in JSON format)
        String jsonResponse = result.getResponse().getContentAsString();

        String expectedResponse = """
                {
                  "id":1,
                  "task":"Write integration test",
                  "completed":false
                }
                """;

        JSONAssert.assertEquals(expectedResponse, jsonResponse, true);

        // Step 2: Delete the created todo item
        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isOk());

        // Step 3: Verify that the todo item can no longer be retrieved
        mockMvc.perform(get("/todos/1"))
                .andExpect(status().isNotFound());
    }

}
