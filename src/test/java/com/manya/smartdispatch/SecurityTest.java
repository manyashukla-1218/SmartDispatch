package com.manya.smartdispatch;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired org.springframework.test.web.servlet.MockMvc mvc;

    @Test
    void anonymousIsRejected() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
    }

    @Test
    void dispatcherCannotAddRiders() throws Exception {
        mvc.perform(post("/api/riders")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_DISPATCHER")))
                        .contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
    }
}
