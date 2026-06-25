package com.example.campuserrand.service;

import com.example.campuserrand.dto.response.PageResponse;
import com.example.campuserrand.entity.SysNotice;

public interface NoticeService {
    PageResponse<SysNotice> getNoticeList(Long userId, Integer page, Integer size);
    void markRead(Long userId, Long noticeId);
}