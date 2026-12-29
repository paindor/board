package com.temp.board;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:board_test;MODE=MariaDB;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@AutoConfigureMockMvc
@Transactional
class BoardApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void emptyBoardAndMissingPost() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/board"));
        mvc.perform(get("/board"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("첫 글 쓰기")));
        mvc.perform(get("/board/999"))
            .andExpect(status().isNotFound())
            .andExpect(view().name("board/missing"));
    }

    @Test
    void lastPartialPageShowsOldestPostsAndKeepsPageInLinks() throws Exception {
        for (int i = 1; i <= 12; i++) {
            db.update("INSERT INTO board_post (title, writer, content) VALUES (?, ?, ?)",
                    "글 " + i + "번", "작성자 " + i, "내용");
        }
        mvc.perform(get("/board"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("글 12번")))
            .andExpect(content().string(containsString("/board?page=2")))
            .andExpect(content().string(not(containsString("href=\"\""))))
            .andExpect(content().string(not(containsString("글 2번"))));
        mvc.perform(get("/board?page=2"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("글 1번")))
            .andExpect(content().string(containsString("작성자 2")))
            .andExpect(content().string(containsString("/board/create?page=2")))
            .andExpect(content().string(not(containsString("href=\"\""))))
            .andExpect(content().string(not(containsString("글 3번"))));
    }

    @Test
    void createReadEditAndDeletePost() throws Exception {
        mvc.perform(get("/board/create?page=2"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("/board?page=2")));

        mvc.perform(post("/board/create").param("title", "첫 글").param("author", "하늘")
                .param("content", "<script>alert(1)</script>\n두 번째 줄"))
            .andExpect(status().is3xxRedirection());
        Long id = db.queryForObject("SELECT id FROM board_post", Long.class);
        String url = "/board/" + id;
        mvc.perform(get(url + "?page=2"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("하늘")))
            .andExpect(content().string(containsString("&lt;script&gt;")))
            .andExpect(content().string(containsString(url + "/update?page=2")));

        mvc.perform(get(url + "/update?page=2"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("두 번째 줄")));
        mvc.perform(post(url + "/update").param("page", "2").param("title", "고친 글")
                .param("author", "바다").param("content", "고친 내용"))
            .andExpect(redirectedUrl(url + "?page=2"));
        mvc.perform(get(url))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("고친 글")))
            .andExpect(content().string(containsString("바다")))
            .andExpect(content().string(containsString("고친 내용")));

        mvc.perform(post(url + "/delete").param("page", "2"))
            .andExpect(redirectedUrl("/board?page=2"));
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void invalidFieldsKeepFormAndDoNotWrite() throws Exception {
        mvc.perform(post("/board/create").param("title", "  ").param("author", "가".repeat(31))
                .param("content", "작성 중인 내용"))
            .andExpect(model().attributeHasFieldErrors("board", "title", "author"))
            .andExpect(content().string(containsString("작성 중인 내용")));
        mvc.perform(get("/board")).andExpect(content().string(containsString("첫 글 쓰기")));

        mvc.perform(post("/board/42/update").param("page", "2").param("content", " "))
            .andExpect(model().attributeHasFieldErrors("board", "content"))
            .andExpect(content().string(containsString("/board/42/update")))
            .andExpect(content().string(containsString("/board/42?page=2")));
    }
}
