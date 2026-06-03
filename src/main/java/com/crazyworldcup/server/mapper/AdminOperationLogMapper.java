package com.crazyworldcup.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.crazyworldcup.server.domain.entity.AdminOperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminOperationLogMapper extends BaseMapper<AdminOperationLog> {
}
