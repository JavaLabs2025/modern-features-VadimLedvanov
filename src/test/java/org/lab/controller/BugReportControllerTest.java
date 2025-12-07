package org.lab.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lab.dto.BugReportCreateDto;
import org.lab.dto.UpdateBugReportStatusDto;
import org.lab.enums.BugStatus;
import org.lab.service.BugReportService;
import org.lab.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(BugReportController.class)
class BugReportControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    BugReportService service;

    @MockBean
    JwtUtil jwtUtil;

    @Test
    @DisplayName("Должен вернуть все отчёты об ошибке для пользователя")
    @WithMockUser
    void whenGetBugReportsByUserId_thenSuccess() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(get("/bug-reports")
                        .param("userId", userId.toString()))
                .andExpect(status().isOk());

        verify(service).getBugReportsByUserId(userId);
    }

    @Test
    @DisplayName("Должен вернуть список ошибок для отчёта")
    @WithMockUser
    void whenGetAll_thenSuccess() throws Exception {
        UUID project = UUID.randomUUID();

        mockMvc.perform(get("/bug-reports/all")
                        .param("projectId", project.toString()))
                .andExpect(status().isOk());

        verify(service).getAll(project);
    }

    @Test
    @DisplayName("Должен создать отчёт об ошибке")
    @WithMockUser
    void whenCreate_thenSuccess() throws Exception {
        UUID projectId = UUID.randomUUID();
        String title = "title";
        String description = "description";
        UUID assigneeId = UUID.randomUUID();

        BugReportCreateDto createDto = new BugReportCreateDto(
                projectId,
                title,
                description,
                assigneeId
        );

        mockMvc.perform(post("/bug-reports")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk());

        verify(service).create(createDto);
    }

    @Test
    @DisplayName("Должен вернуть отчёт об ошибке")
    @WithMockUser
    void whenGetById_thenSuccess() throws Exception {
        UUID bugId = UUID.randomUUID();

        mockMvc.perform(get("/bug-reports/{bugId}", bugId))
                .andExpect(status().isOk());

        verify(service).getById(bugId);
    }

    @Test
    @DisplayName("Должен обновить статус ошибки")
    @WithMockUser
    void whenUpdateStatus_thenSuccess() throws Exception {
        UUID bugId = UUID.randomUUID();
        UpdateBugReportStatusDto dto = new UpdateBugReportStatusDto(BugStatus.NEW);

        mockMvc.perform(patch("/bug-reports/{bugId}", bugId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(dto)))
                .andExpect(status().isOk());

        verify(service).updateStatus(any(), any(), any());
    }

    @Test
    @DisplayName("Должен протестировать проект")
    @WithMockUser
    void whenTestProject_thenSuccess() throws Exception {
        UUID projectId = UUID.randomUUID();

        mockMvc.perform(get("/bug-reports/test")
                    .param("projectId", projectId.toString()))
                .andExpect(status().isOk());

        verify(service).testProject(any(), any());
    }
}