package com.example.campuserrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.SysNotice;
import com.example.campuserrand.mapper.SysNoticeMapper;
import com.example.campuserrand.service.NoticeService;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl implements NoticeService {
    
    private final SysNoticeMapper sysNoticeMapper;
    
    public NoticeServiceImpl(SysNoticeMapper sysNoticeMapper) {
        this.sysNoticeMapper = sysNoticeMapper;
    }
    
    @Override
    public PageResponse<SysNotice> getNoticeList(Long userId, Integer page, Integer size) {
        Page<SysNotice> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysNotice::getUserId, userId);
        wrapper.orderByDesc(SysNotice::getCreateTime);
        
        Page<SysNotice> noticePage = sysNoticeMapper.selectPage(pageParam, wrapper);
        
        return new PageResponse<>(noticePage.getRecords(), noticePage.getTotal(),
                (int) noticePage.getCurrent(), (int) noticePage.getSize());
    }
    
    @Override
    public void markRead(Long userId, Long noticeId) {
        SysNotice notice = sysNoticeMapper.selectById(noticeId);
        if (notice == null || !notice.getUserId().equals(userId)) {
            throw new IllegalArgumentException("通知不存在");
        }
        
        notice.setIsRead(1);
        sysNoticeMapper.updateById(notice);
    }
}