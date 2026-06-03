package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.PredictionQueryDTO;
import com.crazyworldcup.server.domain.dto.PredictionSubmitDTO;
import com.crazyworldcup.server.domain.entity.Prediction;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementMatchVO;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementRecordVO;
import com.crazyworldcup.server.domain.vo.BatchPredictionSettlementResultVO;
import com.crazyworldcup.server.domain.vo.PredictionRecordVO;
import com.crazyworldcup.server.domain.vo.PredictionSettlementResultVO;

import java.util.List;

public interface PredictionService extends IService<Prediction> {

    Long createPrediction(PredictionSubmitDTO submitDTO);

    PageResponse<PredictionRecordVO> pagePredictions(PredictionQueryDTO queryDTO);

    List<AdminPredictionSettlementMatchVO> listSettlementMatches();

    List<AdminPredictionSettlementRecordVO> listSettlementRecords(Long matchId, Long operatorUserId);

    PredictionSettlementResultVO settleMatchPredictions(Long matchId, Long operatorUserId, boolean forceResettle);

    BatchPredictionSettlementResultVO batchSettlePendingMatches(Long operatorUserId);
}
