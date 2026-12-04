package com.example.records;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.security.test.context.support.WithMockUser(username = "testuser")
class RecordsApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void databaseFailureShowsRetryAndRetainsQuery() throws Exception {
        jdbc.execute("DROP TABLE match_record");
        mvc.perform(get("/").param("player", "峡谷小队长"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(content().string(containsString("示例数据暂时不可用，请重试")))
            .andExpect(content().string(containsString("峡谷小队长")));
    }

    @Test void homeShowsDefaultExampleAndLabelsData() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
            .andExpect(content().string(containsString("未接入官方接口")))
            .andExpect(model().attribute("matches", hasSize(4)))
            .andExpect(content().string(containsString("星河旅人")));
    }

    @Test void emptyAndOverlongQueriesShowValidation() throws Exception {
        mvc.perform(get("/").param("player", "  "))
            .andExpect(status().isOk()).andExpect(content().string(containsString("请输入示例玩家昵称")));
        mvc.perform(get("/").param("player", "a".repeat(101)))
            .andExpect(status().isOk()).andExpect(content().string(containsString("昵称不能超过")));
    }

    @Test void searchReturnsSeededMatchesAndComputedSummary() throws Exception {
        mvc.perform(get("/").param("player", "  星河旅人  "))
            .andExpect(status().isOk()).andExpect(model().attribute("wins", 3L))
            .andExpect(model().attribute("winRate", 75L))
            .andExpect(model().attribute("matches", hasSize(4)))
            .andExpect(content().string(containsString("孙尚香")))
            .andExpect(content().string(not(containsString("亚瑟"))));
    }

    @Test void unknownAndInjectionLikeQueriesShowEmptyStateAndEscapeInput() throws Exception {
        mvc.perform(get("/").param("player", "<script>' OR 1=1 --"))
            .andExpect(status().isOk()).andExpect(model().attribute("matches", hasSize(0)))
            .andExpect(content().string(containsString("昵称不能包含尖括号或控制字符")))
            .andExpect(content().string(not(containsString("<script>"))));
    }
}
