package com.manya.smartdispatch;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RateLimitTest {
    @Autowired MockMvc mvc;

    @Test
    void tooManyLoginAttemptsGet429() throws Exception {
        // 25 calls: over the limit even if the minute window rolls over midway
        for (int i = 0; i < 24; i++) {
            mvc.perform(post("/api/auth/login").contentType("application/json").content("{}"));
        }
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{}"))
                .andExpect(status().isTooManyRequests());
    }
}
