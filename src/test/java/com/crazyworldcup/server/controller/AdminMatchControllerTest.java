package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.vo.MatchListItemVO;
import com.crazyworldcup.server.service.MatchInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminMatchControllerTest {

    @Mock
    private MatchInfoService matchInfoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.buildMockMvc(new AdminMatchController(matchInfoService));
    }

    @Test
    void pageMatchesReturnsPagedPayload() throws Exception {
        MatchListItemVO itemVO = new MatchListItemVO();
        itemVO.setMatchNo("M001");
        itemVO.setHomeTeamName("Qatar");
        itemVO.setAwayTeamName("Ecuador");
        when(matchInfoService.pageMatches(any())).thenReturn(PageResponse.of(1, 10, 1, Collections.singletonList(itemVO)));

        mockMvc.perform(get("/admin/matches")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].matchNo").value("M001"));
    }

    @Test
    void createMatchReturnsSuccessMessage() throws Exception {
        when(matchInfoService.createMatch(any())).thenReturn(2049010789781417985L);

        String requestBody = "{"
                + "\"matchNo\":\"M099\","
                + "\"stage\":\"Group Stage\","
                + "\"groupName\":\"Group A\","
                + "\"homeTeamName\":\"Team A\","
                + "\"awayTeamName\":\"Team B\","
                + "\"status\":0,"
                + "\"kickoffTime\":1735689600000"
                + "}";

        mockMvc.perform(post("/admin/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("比赛创建成功"))
                .andExpect(jsonPath("$.data").value("2049010789781417985"));
    }

    @Test
    void deleteMatchCallsServiceAndReturnsSuccessMessage() throws Exception {
        mockMvc.perform(delete("/admin/matches/{matchId}", 2001L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("比赛删除成功"));

        verify(matchInfoService).deleteMatch(eq(2001L));
    }
}
