package org.lab.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lab.dto.TicketCreateDto;
import org.lab.dto.UpdateAssigneeDto;
import org.lab.dto.UpdateTicketStatusDto;
import org.lab.enums.TicketStatus;
import org.lab.service.TicketService;
import org.lab.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(TicketController.class)
class TicketControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    TicketService service;

    @MockBean
    JwtUtil jwtUtil;

    @Test
    @DisplayName("Должен вернуть все тикеты пользователя")
    void whenGetTicketByUserId() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(get("/tickets")
                    .param("userId", userId.toString()))
                .andExpect(status().isOk());

        verify(service).getTicketsByUserId(userId);
    }

    @Test
    @DisplayName("Должен создать тикет")
    void whenCreate_thenSuccess() throws Exception {
        UUID projectId = UUID.randomUUID();
        UUID milestoneId = UUID.randomUUID();
        UUID assigneeId = UUID.randomUUID();
        String title = "title";
        String description = "test";

        TicketCreateDto createDto = new TicketCreateDto(
                projectId,
                milestoneId,
                title,
                description,
                assigneeId
        );


        mockMvc.perform(post("/tickets")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk());

        verify(service).create(createDto);
    }

    @Test
    @DisplayName("Должен вернуть тикет")
    void whenGetById_thenSuccess() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/tickets/{id}", id))
                .andExpect(status().isOk());

        verify(service).getById(id);
    }

    @Test
    @DisplayName("Должен обновить assignee")
    void whenUpdateAssignee_thenSuccess() throws Exception {
        UpdateAssigneeDto dto = new UpdateAssigneeDto(UUID.randomUUID());

        mockMvc.perform(patch("/tickets/{id}/assign", UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(dto)))
                .andExpect(status().isOk());

        verify(service).updateAssignee(any(), any(), any());
    }

    @Test
    @DisplayName("Должен выполнить задачу")
    void whenExecute_thenSuccess() throws Exception {
        UpdateTicketStatusDto dto = new UpdateTicketStatusDto(TicketStatus.ACCEPTED);

        mockMvc.perform(patch("/tickets/{id}/execute", UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(dto)))
                .andExpect(status().isOk());

        verify(service).updateStatus(any(), any(), any());
    }
}