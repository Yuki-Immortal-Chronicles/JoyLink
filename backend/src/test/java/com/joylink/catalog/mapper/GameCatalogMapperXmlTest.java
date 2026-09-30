package com.joylink.catalog.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

// AI 辅助：XML 加载验证思路经 Codex 协助整理，断言由项目使用者复核。
class GameCatalogMapperXmlTest {

    @Test
    void mapperXmlDeclaresTheListCountAndDetailStatements() throws IOException {
        Configuration configuration = new Configuration();
        try (InputStream stream = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("mapper/catalog/GameCatalogMapper.xml")) {
            assertThat(stream).isNotNull();
            new XMLMapperBuilder(
                    stream,
                    configuration,
                    "mapper/catalog/GameCatalogMapper.xml",
                    configuration.getSqlFragments()).parse();
        }

        assertThat(configuration.hasStatement("com.joylink.catalog.mapper.GameCatalogMapper.findGames"))
                .isTrue();
        assertThat(configuration.hasStatement("com.joylink.catalog.mapper.GameCatalogMapper.countGames"))
                .isTrue();
        assertThat(configuration.hasStatement("com.joylink.catalog.mapper.GameCatalogMapper.findGameById"))
                .isTrue();

        assertThat(configuration.getMappedStatement("com.joylink.catalog.mapper.GameCatalogMapper.findGameById")
                .getBoundSql(Map.of("id", 1L)).getSql())
                .contains("g.id = ?");
    }
}
