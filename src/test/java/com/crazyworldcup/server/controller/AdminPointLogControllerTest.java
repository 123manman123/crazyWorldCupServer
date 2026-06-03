package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.vo.AdminPointLogItemVO;
import com.crazyworldcup.server.service.PointLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminPointLogControllerTest {

    @Mock
    private PointLogService pointLogService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.buildMockMvc(new AdminPointLogController(pointLogService));
    }

    @Test
    void pagePointLogsReturnsPagedPayload() throws Exception {
        AdminPointLogItemVO itemVO = new AdminPointLogItemVO();
        itemVO.setNickname("tester");
        itemVO.setPhone("13800000000");
        itemVO.setChangeType(1);
        itemVO.setChangePoints(5);
        itemVO.setBalanceAfter(15);
        itemVO.setSourceType("PREDICTION");
        itemVO.setRemark("竞猜结算");
        when(pointLogService.pageAdminPointLogs(any()))
                .thenReturn(PageResponse.of(1, 10, 1, Collections.singletonList(itemVO)));

        mockMvc.perform(get("/admin/point-logs")
                        .param("sourceType", "PREDICTION")
                        .param("changeType", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records[0].nickname").value("tester"))
                .andExpect(jsonPath("$.data.records[0].sourceType").value("PREDICTION"));
    }

    @Test
    void pagePointLogsWithInvalidCurrentReturnsBadRequestPayload() throws Exception {
        mockMvc.perform(get("/admin/point-logs")
                        .param("current", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("当前页码不能小于 1"));
    }
}
