package com.joylink.catalog.dto;

import java.util.List;

/**
 * 目录分页响应。
 *
 * AI 辅助：分页字段命名经 Codex 建议，并作为本次项目约定记录。
 */
public record GameCatalogPage(
        int page,
        int size,
        long total,
        List<GameCatalogItem> items) {
}
