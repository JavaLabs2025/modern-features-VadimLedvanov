package org.lab.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lab.dto.AuthResponseDto;
import org.lab.dto.LabUserCreateDto;
import org.lab.service.LabUserService;
import org.lab.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    LabUserService service;

    @MockBean
    JwtUtil jwtUtil;

    @Test
    @DisplayName(value = "Должен зарегистрировать пользователя")
    void whenRegister_thenSuccess() throws Exception {
        LabUserCreateDto createDto = new LabUserCreateDto("username", "password");

        mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk());

        verify(service).create(createDto);
    }

    @Test
    @DisplayName("Должен вернуть JWT токен")
    void whenLogin_thenSuccess() throws Exception {
        LabUserCreateDto createDto = new LabUserCreateDto("username", "password");

        AuthResponseDto expected = new AuthResponseDto("jwt-token");

        when(service.login(createDto)).thenReturn(expected);

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(createDto)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        AuthResponseDto actual = objectMapper.readValue(responseBody, AuthResponseDto.class);

        assertEquals(expected, actual);
        verify(service).login(createDto);
    }
}