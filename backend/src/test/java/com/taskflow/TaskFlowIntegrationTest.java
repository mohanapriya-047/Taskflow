package com.taskflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.entity.ManagerInvitation;
import com.taskflow.entity.OtpPurpose;
import com.taskflow.repository.*;
import com.taskflow.service.EmailService;
import com.taskflow.util.TokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskFlowIntegrationTest {
    private static final String PASSWORD = "Passw0rd1";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired ProjectRepository projects;
    @Autowired OtpRepository otps;
    @Autowired ManagerInvitationRepository invitations;
    @MockitoBean EmailService emailService;

    record Result(int status, JsonNode body) {
        JsonNode data() { return body.get("data"); }
    }

    @BeforeEach
    void clean() {
        projects.deleteAll();
        otps.deleteAll();
        users.deleteAll();
        invitations.deleteAll();
    }

    private Result call(HttpMethod method, String url, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.request(method, url);
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body));
        var response = mvc.perform(request).andReturn().getResponse();
        return new Result(response.getStatus(), mapper.readTree(response.getContentAsString()));
    }

    private Result post(String url, Object body) throws Exception {
        return call(HttpMethod.POST, url, null, body);
    }

    private Result register(String name, String role, String invitation) throws Exception {
        return post("/api/auth/register", Map.of("email", name + "@example.com", "username", name,
                "password", PASSWORD, "confirmPassword", PASSWORD, "phoneNumber", "9876543210",
                "role", role, "invitationCode", invitation));
    }

    private void invite(String name) {
        ManagerInvitation invitation = new ManagerInvitation();
        invitation.setEmail(name + "@example.com");
        invitation.setCodeHash(TokenUtil.sha256("invite-" + name));
        invitation.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));
        invitation.setCreatedAt(Instant.now());
        invitations.save(invitation);
    }

    private long employee(String name) throws Exception {
        Result result = register(name, "EMPLOYEE", "");
        assertEquals(201, result.status());
        return result.data().get("id").asLong();
    }

    private String lastCode(OtpPurpose purpose) {
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendOtp(anyString(), code.capture(), eq(purpose), anyLong());
        return code.getValue();
    }

    private static String wrong(String code) {
        return code.equals("000000") ? "111111" : "000000";
    }

    private Result login(String name, String password, String role) throws Exception {
        return post("/api/auth/login", Map.of("username", name, "password", password, "role", role));
    }

    private String employeeToken(String name) throws Exception {
        return login(name, PASSWORD, "EMPLOYEE").data().get("token").asText();
    }

    private String managerToken(String name) throws Exception {
        invite(name);
        assertEquals(201, register(name, "MANAGER", "invite-" + name).status());
        Result first = login(name, PASSWORD, "MANAGER");
        assertTrue(first.data().get("otpRequired").asBoolean());
        assertTrue(first.data().get("token").isNull(), "no JWT before the OTP");
        Result verified = post("/api/auth/verify-manager-otp", Map.of(
                "challengeToken", first.data().get("challengeToken").asText(),
                "otp", lastCode(OtpPurpose.MANAGER_LOGIN)));
        assertEquals(200, verified.status());
        return verified.data().get("token").asText();
    }

    private Map<String, Object> project(long employeeId) {
        return Map.of("projectName", "Website", "description", "Build it", "assignedEmployeeId", employeeId,
                "startDate", LocalDate.now().minusDays(10).toString(),
                "deadline", LocalDate.now().minusDays(2).toString(), "priority", "HIGH");
    }

    @Test
    void managerNeedsAValidSingleUseInvitation() throws Exception {
        assertEquals(403, register("boss", "MANAGER", "").status());
        invite("boss");
        assertEquals(403, register("intruder", "MANAGER", "invite-boss").status());
        assertEquals(201, register("boss", "MANAGER", "invite-boss").status());
        assertEquals(403, register("boss", "MANAGER", "invite-boss").status());
        assertTrue(users.findByUsernameIgnoreCase("boss").orElseThrow().getPassword().startsWith("$2"));
    }

    @Test
    void registrationRejectsDuplicatesAndBadInput() throws Exception {
        employee("asha");
        assertEquals(409, register("asha", "EMPLOYEE", "").status());
        Result bad = post("/api/auth/register", Map.of("email", "nope", "username", "x", "password", "a",
                "confirmPassword", "a", "phoneNumber", "12", "role", "EMPLOYEE"));
        assertEquals(400, bad.status());
        assertTrue(bad.body().get("errors").has("email"));
    }

    @Test
    void otpIsLimitedSingleUseAndExpires() throws Exception {
        invite("boss");
        register("boss", "MANAGER", "invite-boss");
        String challenge = login("boss", PASSWORD, "MANAGER").data().get("challengeToken").asText();
        String code = lastCode(OtpPurpose.MANAGER_LOGIN);
        for (int i = 0; i < 5; i++) {
            assertEquals(400, post("/api/auth/verify-manager-otp",
                    Map.of("challengeToken", challenge, "otp", wrong(code))).status());
        }
        assertEquals(429, post("/api/auth/verify-manager-otp",
                Map.of("challengeToken", challenge, "otp", code)).status());

        String second = login("boss", PASSWORD, "MANAGER").data().get("challengeToken").asText();
        var stored = otps.findAll().stream().reduce((a, b) -> b.getId() > a.getId() ? b : a).orElseThrow();
        stored.setExpiryTime(Instant.now().minusSeconds(1));
        otps.save(stored);
        assertEquals(400, post("/api/auth/verify-manager-otp",
                Map.of("challengeToken", second, "otp", lastCode(OtpPurpose.MANAGER_LOGIN))).status());

        String third = login("boss", PASSWORD, "MANAGER").data().get("challengeToken").asText();
        Map<String, String> good = Map.of("challengeToken", third, "otp", lastCode(OtpPurpose.MANAGER_LOGIN));
        assertEquals(200, post("/api/auth/verify-manager-otp", good).status());
        assertEquals(400, post("/api/auth/verify-manager-otp", good).status());
    }

    @Test
    void rolesAndOwnershipAreEnforced() throws Exception {
        long ravi = employee("ravi");
        employee("meena");
        String boss = managerToken("boss");
        String otherBoss = managerToken("other");
        Result created = call(HttpMethod.POST, "/api/manager/projects", boss, project(ravi));
        assertEquals(201, created.status());
        assertTrue(created.data().get("overdue").asBoolean());
        String id = created.data().get("id").asText();
        String raviToken = employeeToken("ravi");
        String meenaToken = employeeToken("meena");

        assertEquals(401, call(HttpMethod.GET, "/api/manager/projects", null, null).status());
        assertEquals(403, call(HttpMethod.GET, "/api/manager/projects", raviToken, null).status());
        assertEquals(401, login("ravi", PASSWORD, "MANAGER").status());
        assertEquals(404, call(HttpMethod.PUT, "/api/manager/projects/" + id, otherBoss, project(ravi)).status());
        assertEquals(404, call(HttpMethod.DELETE, "/api/manager/projects/" + id, otherBoss, null).status());
        assertEquals(404, call(HttpMethod.PATCH, "/api/employee/projects/" + id + "/status", meenaToken,
                Map.of("status", "COMPLETED")).status());

        Result updated = call(HttpMethod.PATCH, "/api/employee/projects/" + id + "/status", raviToken,
                Map.of("status", "COMPLETED", "projectName", "Hacked", "priority", "LOW"));
        assertEquals(200, updated.status());
        assertEquals("Website", updated.data().get("projectName").asText());
        assertEquals("HIGH", updated.data().get("priority").asText());
        assertFalse(updated.data().get("overdue").asBoolean());

        Result edited = call(HttpMethod.PUT, "/api/manager/projects/" + id, boss, project(ravi));
        assertEquals("COMPLETED", edited.data().get("status").asText());
        assertEquals(1, call(HttpMethod.GET, "/api/manager/dashboard", boss, null).data().get("completed").asInt());
        assertEquals(0, call(HttpMethod.GET, "/api/manager/dashboard", otherBoss, null).data().get("total").asInt());
        assertEquals(0, call(HttpMethod.GET, "/api/manager/projects?search=zzz", boss, null).data().size());
        assertEquals(2, call(HttpMethod.GET, "/api/manager/progress", boss, null).data().size());
        assertEquals(200, call(HttpMethod.DELETE, "/api/manager/projects/" + id, boss, null).status());
    }

    @Test
    void passwordResetWorksOnceAndSignsOutOldSessions() throws Exception {
        employee("ravi");
        String oldToken = employeeToken("ravi");
        assertEquals(200, post("/api/auth/forgot-password", Map.of("identifier", "nobody")).status());
        assertEquals(200, post("/api/auth/forgot-password", Map.of("identifier", "ravi@example.com")).status());
        String code = lastCode(OtpPurpose.PASSWORD_RESET);
        assertEquals(400, post("/api/auth/verify-reset-otp",
                Map.of("identifier", "ravi", "otp", wrong(code))).status());
        Result verified = post("/api/auth/verify-reset-otp", Map.of("identifier", "ravi", "otp", code));
        assertEquals(200, verified.status());
        Map<String, String> reset = Map.of("resetToken", verified.data().get("resetToken").asText(),
                "newPassword", "NewPassw0rd", "confirmPassword", "NewPassw0rd");
        assertEquals(200, post("/api/auth/reset-password", reset).status());
        assertEquals(400, post("/api/auth/reset-password", reset).status());
        assertEquals(401, call(HttpMethod.GET, "/api/employee/projects", oldToken, null).status());
        assertEquals(401, login("ravi", PASSWORD, "EMPLOYEE").status());
        assertEquals(200, login("ravi", "NewPassw0rd", "EMPLOYEE").status());
    }
}
