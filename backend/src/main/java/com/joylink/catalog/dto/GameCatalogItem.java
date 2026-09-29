package com.joylink.catalog.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 访客可见的游戏目录字段。
 *
 * AI 辅助：字段初稿经 Codex 协助整理，并由项目使用者按数据库设计复核。
 */
public record GameCatalogItem(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        String coverUrl,
        Integer minPlayers,
        Integer maxPlayers,
        BigDecimal dailyRent,
        BigDecimal deposit,
        Integer totalQuantity,
        Integer availableQuantity,
        List<String> languages) {
}
