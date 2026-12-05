package com.example.forum.integration;

import com.example.forum.model.Role;
import com.example.forum.model.User;
import com.example.forum.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** FORUMS-5: @PreAuthorize("hasRole('ADMIN')") must be enforced (method security enabled). */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:adminauthtest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminEndpointAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    private User newTarget(String name) {
        return userService.registerUser(name, "Passw0rd!123", name + "@example.com", name, Role.USER);
    }

    @Test
    @WithMockUser(username = "regular", roles = "USER")
    void nonAdminCannotUpdateUserStatus() throws Exception {
        User target = newTarget("target-user");

        mockMvc.perform(put("/api/users/{id}/status", target.getId()).param("active", "false"))
                .andExpect(status().isForbidden());

        assertTrue(userService.getUserById(target.getId()).isActive(),
                "non-admin must not be able to deactivate a user");
    }

    @Test
    @WithMockUser(username = "boss", roles = "ADMIN")
    void adminCanUpdateUserStatus() throws Exception {
        User target = newTarget("target-user-2");

        mockMvc.perform(put("/api/users/{id}/status", target.getId()).param("active", "false"))
                .andExpect(status().isOk());
    }
}
