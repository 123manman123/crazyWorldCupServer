package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.domain.dto.UserRegisterDTO;
import com.crazyworldcup.server.domain.vo.LoginResultVO;
import com.crazyworldcup.server.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.buildMockMvc(new AuthController(authService));
        objectMapper = new ObjectMapper();
    }

    @Test
    void registerReturnsWrappedLoginResult() throws Exception {
        LoginResultVO resultVO = new LoginResultVO();
        resultVO.setUserId(1001L);
        resultVO.setNickname("tester");
        resultVO.setUserType(0);
        resultVO.setStatus(1);
        resultVO.setAccessToken("token-123");
        resultVO.setExpiresIn(7200L);
        when(authService.register(any(UserRegisterDTO.class))).thenReturn(resultVO);

        String requestBody = "{"
                + "\"nickname\":\"tester\","
                + "\"password\":\"123456\","
                + "\"phone\":\"13800000000\""
                + "}";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("注册成功"))
                .andExpect(jsonPath("$.data.userId").value(1001))
                .andExpect(jsonPath("$.data.nickname").value("tester"))
                .andExpect(jsonPath("$.data.accessToken").value("token-123"));
    }

    @Test
    void registerWithBlankNicknameReturnsBadRequestPayload() throws Exception {
        String requestBody = "{"
                + "\"nickname\":\"\","
                + "\"password\":\"123456\""
                + "}";

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户昵称不能为空"));
    }
}
