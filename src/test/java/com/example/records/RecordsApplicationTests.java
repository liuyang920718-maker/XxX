package com.example.records;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RecordsApplicationTests {
    @Autowired MockMvc mvc;

    @Test void homePromptsForSearchAndLabelsData() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
            .andExpect(content().string(containsString("未接入官方接口")))
            .andExpect(content().string(containsString("开启你的战绩回顾")));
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
            .andExpect(content().string(containsString("没有找到相关战绩")))
            .andExpect(content().string(not(containsString("<script>"))));
    }
}
