package com.joylink.catalog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.joylink.catalog.mapper.model.GameCatalogRow;
import com.joylink.catalog.model.CatalogQuery;

/**
 * 只读目录查询的 MyBatis 映射接口。
 *
 * AI辅助：查询边界经项目使用者确认，SQL 由项目使用者结合数据库字段复核。
 */
@Mapper
public interface GameCatalogMapper {

    List<GameCatalogRow> findGames(CatalogQuery query);

    long countGames(CatalogQuery query);

    GameCatalogRow findGameById(@Param("id") long id);
}
