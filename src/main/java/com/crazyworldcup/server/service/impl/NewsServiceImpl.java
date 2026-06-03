package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminNewsSaveDTO;
import com.crazyworldcup.server.domain.dto.NewsQueryDTO;
import com.crazyworldcup.server.domain.entity.News;
import com.crazyworldcup.server.domain.vo.NewsDetailVO;
import com.crazyworldcup.server.domain.vo.NewsListItemVO;
import com.crazyworldcup.server.mapper.NewsMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.NewsService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    private static final int STATUS_DRAFT = 0;
    private static final int STATUS_PUBLISHED = 1;

    private final AdminOperationLogService adminOperationLogService;

    public NewsServiceImpl(AdminOperationLogService adminOperationLogService) {
        this.adminOperationLogService = adminOperationLogService;
    }

    @Override
    public PageResponse<NewsListItemVO> pageNews(NewsQueryDTO queryDTO) {
        Page<News> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(queryDTO.getCategory()), News::getCategory, queryDTO.getCategory())
                .eq(queryDTO.getStatus() != null, News::getStatus, queryDTO.getStatus())
                .and(StringUtils.hasText(queryDTO.getKeyword()), item ->
                        item.like(News::getTitle, queryDTO.getKeyword())
                                .or()
                                .like(News::getSummary, queryDTO.getKeyword()))
                .orderByDesc(News::getIsTop)
                .orderByDesc(News::getPublishTime)
                .orderByDesc(News::getCreatedAt);

        Page<News> newsPage = page(page, wrapper);
        List<NewsListItemVO> records = newsPage.getRecords().stream()
                .map(this::toListItemVO)
                .collect(Collectors.toList());
        return PageResponse.of(newsPage.getCurrent(), newsPage.getSize(), newsPage.getTotal(), records);
    }

    @Override
    public NewsDetailVO getNewsDetail(Long id) {
        News news = getById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资讯不存在");
        }
        NewsDetailVO detailVO = new NewsDetailVO();
        BeanUtils.copyProperties(news, detailVO);
        return detailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createNews(AdminNewsSaveDTO saveDTO) {
        validateSaveDTO(saveDTO);

        long now = System.currentTimeMillis();
        News news = new News();
        fillNews(news, saveDTO, now);
        news.setCreatedAt(now);
        news.setUpdatedAt(now);
        save(news);
        adminOperationLogService.record(
                null,
                "NEWS_CREATE",
                "NEWS",
                news.getId(),
                "创建资讯：" + news.getTitle()
        );
        return news.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNews(Long id, AdminNewsSaveDTO saveDTO) {
        News news = getById(id);
        if (news == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资讯不存在");
        }

        validateSaveDTO(saveDTO);
        fillNews(news, saveDTO, System.currentTimeMillis());
        updateById(news);
        adminOperationLogService.record(
                null,
                "NEWS_UPDATE",
                "NEWS",
                news.getId(),
                "更新资讯：" + news.getTitle()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(Long id) {
        News news = getById(id);
        if (news == null || !removeById(id)) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资讯不存在");
        }
        adminOperationLogService.record(
                null,
                "NEWS_DELETE",
                "NEWS",
                id,
                "删除资讯：" + news.getTitle()
        );
    }

    private void fillNews(News news, AdminNewsSaveDTO saveDTO, long now) {
        news.setTitle(saveDTO.getTitle().trim());
        news.setSummary(normalizeText(saveDTO.getSummary()));
        news.setContent(normalizeText(saveDTO.getContent()));
        news.setCategory(normalizeText(saveDTO.getCategory()));
        news.setCoverImage(normalizeText(saveDTO.getCoverImage()));
        news.setStatus(saveDTO.getStatus());
        news.setIsTop(saveDTO.getIsTop());
        news.setPublishTime(resolvePublishTime(saveDTO, now));
        news.setUpdatedAt(now);
    }

    private Long resolvePublishTime(AdminNewsSaveDTO saveDTO, long now) {
        if (saveDTO.getStatus() == STATUS_PUBLISHED) {
            return saveDTO.getPublishTime() != null && saveDTO.getPublishTime() > 0 ? saveDTO.getPublishTime() : now;
        }
        return saveDTO.getPublishTime();
    }

    private void validateSaveDTO(AdminNewsSaveDTO saveDTO) {
        if (saveDTO.getStatus() == null || (saveDTO.getStatus() != STATUS_DRAFT && saveDTO.getStatus() != STATUS_PUBLISHED)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "资讯状态不合法");
        }
        if (saveDTO.getIsTop() == null || (saveDTO.getIsTop() != 0 && saveDTO.getIsTop() != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "置顶状态不合法");
        }
        if (!StringUtils.hasText(saveDTO.getContent()) && !StringUtils.hasText(saveDTO.getSummary())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "资讯摘要和正文至少需要填写一项");
        }
    }

    private NewsListItemVO toListItemVO(News news) {
        NewsListItemVO itemVO = new NewsListItemVO();
        BeanUtils.copyProperties(news, itemVO);
        return itemVO;
    }

    private String normalizeText(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
