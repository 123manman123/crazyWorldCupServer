package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminNewsSaveDTO;
import com.crazyworldcup.server.domain.dto.NewsQueryDTO;
import com.crazyworldcup.server.domain.entity.News;
import com.crazyworldcup.server.domain.vo.NewsDetailVO;
import com.crazyworldcup.server.domain.vo.NewsListItemVO;

public interface NewsService extends IService<News> {

    PageResponse<NewsListItemVO> pageNews(NewsQueryDTO queryDTO);

    NewsDetailVO getNewsDetail(Long id);

    Long createNews(AdminNewsSaveDTO saveDTO);

    void updateNews(Long id, AdminNewsSaveDTO saveDTO);

    void deleteNews(Long id);
}
