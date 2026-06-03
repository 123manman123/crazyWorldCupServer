package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.vo.GroupStandingVO;
import com.crazyworldcup.server.service.GroupStandingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminGroupStandingControllerTest {

    @Mock
    private GroupStandingService groupStandingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.buildMockMvc(new AdminGroupStandingController(groupStandingService));
    }

    @Test
    void pageStandingsReturnsPagedPayload() throws Exception {
        GroupStandingVO itemVO = new GroupStandingVO();
        itemVO.setGroupName("Group A");
        itemVO.setTeamName("Netherlands");
        itemVO.setPoints(7);
        when(groupStandingService.pageAdminStandings(any()))
                .thenReturn(PageResponse.of(1, 10, 1, Collections.singletonList(itemVO)));

        mockMvc.perform(get("/admin/standings")
                        .param("groupName", "Group A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records[0].teamName").value("Netherlands"))
                .andExpect(jsonPath("$.data.records[0].points").value(7));
    }

    @Test
    void createStandingWithMissingTeamNameReturnsBadRequestPayload() throws Exception {
        String requestBody = "{"
                + "\"groupName\":\"Group A\","
                + "\"played\":3,"
                + "\"winCount\":2,"
                + "\"drawCount\":1,"
                + "\"loseCount\":0,"
                + "\"goalsFor\":5,"
                + "\"goalsAgainst\":2,"
                + "\"rankNo\":1"
                + "}";

        mockMvc.perform(post("/admin/standings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("球队名称不能为空"));
    }
}
