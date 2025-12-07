package org.lab.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lab.dto.MilestoneCreateDto;
import org.lab.dto.MilestoneUpdateStatusDto;
import org.lab.enums.MilestoneStatus;
import org.lab.service.MilestoneService;
import org.lab.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(MilestoneController.class)
class MilestoneControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    MilestoneService service;

    @MockBean
    JwtUtil jwtUtil;

    @Test
    @DisplayName("Должен создать майлстоун")
    void whenCreate_thenSuccess() throws Exception {
        UUID projectId = UUID.randomUUID();
        String name = "name";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(1);

        MilestoneCreateDto createDto = new MilestoneCreateDto(projectId, name, startDate, endDate);

        mockMvc.perform(post("/milestones")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk());

        verify(service).create(createDto);
    }

    @Test
    @DisplayName("Должен вернуть майлстоун")
    void whenGetById_thenSuccess() throws Exception {
        UUID milestoneId = UUID.randomUUID();

        mockMvc.perform(get("/milestones/{id}", milestoneId))
                .andExpect(status().isOk());

        verify(service).getById(milestoneId);
    }

    @Test
    @DisplayName("Должен обновить статус")
    void whenUpdateStatus_thenSuccess() throws Exception {
        UUID id = UUID.randomUUID();
        MilestoneUpdateStatusDto dto = new MilestoneUpdateStatusDto(MilestoneStatus.ACTIVE);

        mockMvc.perform(patch("/milestones/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(dto)))
                .andExpect(status().isOk());

        verify(service).updateStatus(id, dto);
    }
}