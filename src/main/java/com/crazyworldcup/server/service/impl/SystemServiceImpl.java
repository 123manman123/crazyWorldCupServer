package com.crazyworldcup.server.service.impl;

import com.crazyworldcup.server.domain.vo.SystemStatusVO;
import com.crazyworldcup.server.service.SystemService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SystemServiceImpl implements SystemService {

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public SystemStatusVO getSystemStatus() {
        SystemStatusVO statusVO = new SystemStatusVO();
        statusVO.setProjectName(applicationName);
        statusVO.setEnvironment(activeProfile);
        statusVO.setStatus("UP");
        return statusVO;
    }
}
