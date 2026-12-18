package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.BlogStatus;

public interface BlogAccessInfo {
    BlogStatus getBlogStatus();
    String getOwnerEmail();
    Long getViews();
}
