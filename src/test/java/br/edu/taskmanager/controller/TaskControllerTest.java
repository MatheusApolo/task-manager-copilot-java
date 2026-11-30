package br.edu.taskmanager.controller;

import br.edu.taskmanager.entity.TaskStatus;
import br.edu.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldPassTitleAndStatusFiltersToService() throws Exception {
        when(taskService.findAll("copilot", TaskStatus.PENDING)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/tasks")
                        .param("title", "copilot")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(taskService).findAll("copilot", TaskStatus.PENDING);
    }

    @Test
    void shouldReturn400ApiErrorWhenStatusIsInvalid() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "URGENT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.status").value("Valor inválido"));
    }

    @Test
    void shouldReturn400WhenPriorityIsMissing() throws Exception {
        String json = """
                {
                  "title": "Estudar Copilot",
                  "description": "Concluir o laboratório",
                  "status": "PENDING"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.priority").exists());
    }

    @Test
    void shouldReturn400WhenPriorityIsInvalid() throws Exception {
        String json = """
                {
                  "title": "Estudar Copilot",
                  "description": "Concluir o laboratório",
                  "status": "PENDING",
                  "priority": "URGENT"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("JSON inválido"))
                .andExpect(jsonPath("$.errors").exists());
    }
}
