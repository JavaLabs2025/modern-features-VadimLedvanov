package org.lab.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lab.dto.AddUserToProjectDto;
import org.lab.dto.ProjectCreateDto;
import org.lab.enums.ProjectRole;
import org.lab.service.ProjectService;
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
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ProjectService service;

    @MockBean
    JwtUtil jwtUtil;

    @Test
    @DisplayName("Должен вернуть все проекты в которых состоит пользователь")
    void whenGetProjectsByUserId_thenSuccess() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(get("/projects")
                .param("userId", userId.toString()))
            .andExpect(status().isOk());

        verify(service).getProjectsByUserId(userId);
    }

    @Test
    @DisplayName("Должен создать проект")
    void whenCreate() throws Exception {
        String name = "name";
        UUID userId = UUID.randomUUID();

        ProjectCreateDto createDto = new ProjectCreateDto(name, userId);

        mockMvc.perform(post("/projects")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk());

        verify(service).create(createDto);
    }

    @Test
    @DisplayName("Должен получить проект")
    void whenGetById_thenSuccess() throws Exception {
        UUID projectId = UUID.randomUUID();

        mockMvc.perform(get("/projects/{id}", projectId))
                .andExpect(status().isOk());

        verify(service).getById(projectId);
    }

    @Test
    @DisplayName("Должен добавить пользователя в проект")
    void whenAddUserToProject_thenSuccess() throws Exception {
        UUID newUserId = UUID.randomUUID();
        ProjectRole role = ProjectRole.DEVELOPER;
        UUID projectId = UUID.randomUUID();

        AddUserToProjectDto dto = new AddUserToProjectDto(newUserId, role);

        mockMvc.perform(patch("/projects/{id}/members", projectId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(dto)))
                .andExpect(status().isOk());

        verify(service).addUserToProject(any(), any(), any());
    }
}