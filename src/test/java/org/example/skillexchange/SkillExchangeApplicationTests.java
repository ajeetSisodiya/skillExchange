package org.example.skillexchange;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SkillExchangeApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerAndLoginFlow() throws Exception {
        String uniqueEmail = uniqueEmail("newuser");

        AuthResult register = register(uniqueEmail, "password123", "Test User");
        assertNotNull(register.token());

        AuthResult login = login(uniqueEmail, "password123");
        assertNotNull(login.token());
        assertTrue(login.userId() > 0);
    }

    @Test
    void profileReadAndUpdate() throws Exception {
        AuthResult user = register(uniqueEmail("profile"), "password123", "Profile User");

        mockMvc.perform(get("/api/profiles/me")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.email()))
                .andExpect(jsonPath("$.fullName").value("Profile User"));

        mockMvc.perform(put("/api/profiles/me")
                        .header("Authorization", bearer(user.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bio", "I love teaching guitar and design",
                                "location", "Remote-first"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("I love teaching guitar and design"))
                .andExpect(jsonPath("$.location").value("Remote-first"));
    }

    @Test
    void skillCrudAndFilter() throws Exception {
        AuthResult user = register(uniqueEmail("skills"), "password123", "Skill Tester");
        addSkill(user.token(), "Guitar", "Music", "EXPERT", "TEACH");
        addSkill(user.token(), "UI Design", "Design", "INTERMEDIATE", "TEACH");
        addSkill(user.token(), "Java", "Software", "BEGINNER", "LEARN");

        mockMvc.perform(get("/api/skills")
                        .param("direction", "TEACH")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(post("/api/skills")
                        .header("Authorization", bearer(user.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Cooking",
                                "category", "Food",
                                "proficiency", "BEGINNER",
                                "direction", "LEARN"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Cooking"))
                .andExpect(jsonPath("$.direction").value("LEARN"));

        mockMvc.perform(get("/api/skills")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.name == 'Cooking')].direction", contains("LEARN")));
    }

    @Test
    void matchingReturnsExpectedCandidates() throws Exception {
        AuthResult teacher = register(uniqueEmail("teacher"), "password123", "Teacher One");
        AuthResult learner = register(uniqueEmail("learner"), "password123", "Learner Two");

        addSkill(teacher.token(), "Guitar", "Music", "EXPERT", "TEACH");
        addSkill(teacher.token(), "Java", "Software", "BEGINNER", "LEARN");
        addSkill(learner.token(), "Java", "Software", "EXPERT", "TEACH");
        addSkill(learner.token(), "Guitar", "Music", "BEGINNER", "LEARN");

        mockMvc.perform(get("/api/matches")
                        .header("Authorization", bearer(learner.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peopleWhoWantMyTeachSkills", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.peopleWhoWantMyTeachSkills[0].skillName").value("Java"))
                .andExpect(jsonPath("$.peopleWhoWantMyTeachSkills[0].direction").value("LEARN"))
                .andExpect(jsonPath("$.peopleWhoCanTeachMyLearnSkills[0].skillName").value("Guitar"))
                .andExpect(jsonPath("$.peopleWhoCanTeachMyLearnSkills[0].direction").value("TEACH"));
    }

    @Test
    void swapRequestLifecycle() throws Exception {
        AuthResult alice = register(uniqueEmail("alice"), "password123", "Alice Mentor");
        AuthResult bob = register(uniqueEmail("bob"), "password123", "Bob Developer");

        JsonNode bobJava = addSkill(bob.token(), "Java", "Software", "EXPERT", "TEACH");
        JsonNode aliceGuitar = addSkill(alice.token(), "Guitar", "Music", "EXPERT", "TEACH");

        MvcResult createResult = mockMvc.perform(post("/api/swaps")
                        .header("Authorization", bearer(bob.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "receiverUserId", alice.userId(),
                                "teachSkillId", bobJava.get("id").asLong(),
                                "learnSkillId", aliceGuitar.get("id").asLong()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long swapId = created.get("id").asLong();

        mockMvc.perform(post("/api/swaps/{id}/accept", swapId)
                        .header("Authorization", bearer(alice.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/swaps")
                        .header("Authorization", bearer(bob.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACCEPTED"));
    }

    private AuthResult register(String email, String password, String fullName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", password,
                                "fullName", fullName
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthResult(json.get("userId").asLong(), json.get("email").asText(), json.get("token").asText());
    }

    private AuthResult login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthResult(json.get("userId").asLong(), json.get("email").asText(), json.get("token").asText());
    }

    private JsonNode addSkill(String token, String name, String category, String proficiency, String direction) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/skills")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "category", category,
                                "proficiency", proficiency,
                                "direction", direction
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "+" + UUID.randomUUID() + "@example.com";
    }

    private record AuthResult(long userId, String email, String token) {
    }
}
