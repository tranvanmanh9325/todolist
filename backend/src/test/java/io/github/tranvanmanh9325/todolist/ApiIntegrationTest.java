package io.github.tranvanmanh9325.todolist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.github.tranvanmanh9325.todolist.auth.GoogleIdTokenVerifier;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Runs against a real PostgreSQL: {@code docker compose --profile test run --rm backend-test}. */
@SpringBootTest(properties = "app.rate-limit-per-minute=1000")
@AutoConfigureMockMvc
class ApiIntegrationTest {

  private static final String PASSWORD = "Passw0rdTest";

  @Autowired MockMvc mvc;
  @MockitoBean JavaMailSender mailSender;
  @MockitoBean GoogleIdTokenVerifier google;

  private ResultActions send(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
    if (token != null) request.header("Authorization", "Bearer " + token);
    if (json != null) request.contentType(MediaType.APPLICATION_JSON).content(json);
    return mvc.perform(request);
  }

  private static <T> T read(ResultActions result, String path) throws Exception {
    return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
  }

  private static String newEmail() {
    return UUID.randomUUID() + "@example.test";
  }

  private ResultActions register(String email) throws Exception {
    return send(post("/api/v1/auth/register"), null,
        "{\"name\":\"Test\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD))
        .andExpect(status().isCreated());
  }

  private String token() throws Exception {
    return read(register(newEmail()), "$.accessToken");
  }

  private int createTask(String token, String json) throws Exception {
    return read(send(post("/api/v1/tasks"), token, json).andExpect(status().isCreated()), "$.id");
  }

  @Test
  void protectedEndpointsRequireAToken() throws Exception {
    send(get("/api/v1/tasks"), null, null).andExpect(status().isUnauthorized());
  }

  @Test
  void rejectsWeakPasswordsAndDuplicateEmails() throws Exception {
    send(post("/api/v1/auth/register"), null,
        "{\"name\":\"a\",\"email\":\"w@example.test\",\"password\":\"short\"}")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    String email = newEmail();
    register(email);
    send(post("/api/v1/auth/register"), null,
        "{\"name\":\"a\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(email.toUpperCase(), PASSWORD))
        .andExpect(status().isConflict());
  }

  @Test
  void refreshTokensAreSingleUse() throws Exception {
    String body = "{\"refreshToken\":\"%s\"}".formatted((String) read(register(newEmail()), "$.refreshToken"));
    send(post("/api/v1/auth/refresh"), null, body).andExpect(status().isOk());
    send(post("/api/v1/auth/refresh"), null, body).andExpect(status().isUnauthorized());
  }

  @Test
  void browsersGetTheRefreshTokenOnlyAsAnHttpOnlyCookie() throws Exception {
    send(post("/api/v1/auth/register").header("X-Client", "web"), null,
        "{\"name\":\"a\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(newEmail(), PASSWORD))
        .andExpect(status().isCreated())
        .andExpect(cookie().httpOnly("refresh_token", true))
        .andExpect(jsonPath("$.refreshToken").isEmpty());
  }

  @Test
  void theResetEmailFollowsTheReadersLanguage() throws Exception {
    var expected = java.util.Map.of(
        "vi-VN,vi;q=0.9,en;q=0.8", "Mã đặt lại", "fr-FR, ja;q=0.5", "パスワード", "zh-CN", "密码",
        "zh-TW", "password reset", "fr", "password reset", "%%%", "password reset");
    for (var entry : expected.entrySet()) {
      String email = newEmail();
      register(email);
      send(post("/api/v1/auth/password/forgot").header("Accept-Language", entry.getKey()), null,
          "{\"email\":\"%s\"}".formatted(email)).andExpect(status().isAccepted());
      var mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
      verify(mailSender, timeout(5000)).send(mail.capture());
      assertThat(mail.getValue().getSubject()).contains(entry.getValue());
      org.mockito.Mockito.clearInvocations(mailSender);
    }
  }

  @Test
  void theRefreshCookieIsUselessWithoutTheClientHeader() throws Exception {
    var cookie = send(post("/api/v1/auth/register").header("X-Client", "web"), null,
        "{\"name\":\"a\",\"email\":\"%s\",\"password\":\"%s\"}".formatted(newEmail(), PASSWORD))
        .andReturn().getResponse().getCookie("refresh_token");

    send(post("/api/v1/auth/refresh").cookie(cookie), null, "{}").andExpect(status().isForbidden());
    send(post("/api/v1/auth/logout").cookie(cookie), null, "{}").andExpect(status().isForbidden());
    send(post("/api/v1/auth/refresh").cookie(cookie).header("X-Client", "web"), null, "{}")
        .andExpect(status().isOk());
  }

  @Test
  void googleSignInLocksOutWhoeverPreRegisteredTheAddress() throws Exception {
    String email = newEmail();
    String squatter = "{\"refreshToken\":\"%s\"}".formatted((String) read(register(email), "$.refreshToken"));
    when(google.verify("token")).thenReturn(new GoogleIdTokenVerifier.GoogleProfile(email, "Owner", null));

    send(post("/api/v1/auth/google"), null, "{\"idToken\":\"token\"}")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.user.hasPassword").value(false));
    send(post("/api/v1/auth/login"), null, "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD))
        .andExpect(status().isUnauthorized());
    send(post("/api/v1/auth/refresh"), null, squatter).andExpect(status().isUnauthorized());
  }

  @Test
  void usersCannotReachEachOthersData() throws Exception {
    String owner = token();
    String intruder = token();
    int id = createTask(owner, "{\"title\":\"secret\"}");
    send(get("/api/v1/tasks/" + id), intruder, null).andExpect(status().isNotFound());
    send(delete("/api/v1/tasks/" + id), intruder, null).andExpect(status().isNotFound());
    send(get("/api/v1/tasks/" + id + "/comments"), intruder, null).andExpect(status().isNotFound());
    int project = read(send(post("/api/v1/projects"), owner, "{\"name\":\"Work\",\"color\":\"#ff0000\"}"), "$.id");
    send(post("/api/v1/tasks"), intruder, "{\"title\":\"x\",\"projectId\":%d}".formatted(project))
        .andExpect(status().isBadRequest());
  }

  @Test
  void focusTimeAddsUpPerDayAndStaysPrivate() throws Exception {
    String owner = token();
    int task = createTask(owner, "{\"title\":\"deep work\"}");
    String session = "{\"taskId\":%d,\"minutes\":%d,\"day\":\"2026-12-30\"}";
    send(post("/api/v1/focus-sessions"), owner, session.formatted(task, 25)).andExpect(status().isCreated());
    send(post("/api/v1/focus-sessions"), owner, session.formatted(task, 15)).andExpect(status().isCreated());
    send(post("/api/v1/focus-sessions"), owner, session.formatted(task, 0)).andExpect(status().isBadRequest());

    send(delete("/api/v1/tasks/" + task), owner, null).andExpect(status().isNoContent());
    send(get("/api/v1/focus-sessions?from=2026-12-01"), owner, null)
        .andExpect(jsonPath("$[0].day").value("2026-12-30"))
        .andExpect(jsonPath("$[0].minutes").value(40))
        .andExpect(jsonPath("$[0].sessions").value(2));

    String stranger = token();
    send(get("/api/v1/focus-sessions?from=2026-12-01"), stranger, null).andExpect(jsonPath("$").isEmpty());
    int theirs = createTask(owner, "{\"title\":\"mine\"}");
    send(post("/api/v1/focus-sessions"), stranger, session.formatted(theirs, 25)).andExpect(status().isNotFound());
  }

  @Test
  void completingARepeatingTaskSchedulesTheNextOccurrenceOnce() throws Exception {
    String token = token();
    int id = createTask(token,
        "{\"title\":\"standup\",\"dueDate\":\"2027-01-01\",\"repeatRule\":\"WEEKDAYS\"}");
    send(post("/api/v1/tasks/" + id + "/complete"), token, null).andExpect(status().isOk());
    send(post("/api/v1/tasks/" + id + "/reopen"), token, null);
    send(post("/api/v1/tasks/" + id + "/complete"), token, null);
    // 2027-01-01 is a Friday, so the next weekday is Monday the 4th.
    send(get("/api/v1/tasks"), token, null)
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[1].dueDate").value("2027-01-04"));
  }

  @Test
  void taskLifecycle() throws Exception {
    String token = token();
    int id = createTask(token, "{\"title\":\" a \",\"dueTime\":\"10:00\",\"reminderMinutes\":30}");
    send(get("/api/v1/tasks/" + id), token, null)
        .andExpect(jsonPath("$.title").value("a"))
        .andExpect(jsonPath("$.priority").value(4))
        .andExpect(jsonPath("$.dueTime").isEmpty());
    send(put("/api/v1/tasks/" + id), token, "{\"title\":\"b\",\"priority\":1}")
        .andExpect(jsonPath("$.priority").value(1));
    send(post("/api/v1/tasks/" + id + "/comments"), token, "{\"body\":\"hi\"}").andExpect(status().isCreated());
    send(post("/api/v1/tasks/" + id + "/duplicate"), token, null).andExpect(status().isCreated());
    send(post("/api/v1/tasks/" + id + "/archive"), token, null).andExpect(status().isOk());
    send(get("/api/v1/tasks?archived=true"), token, null).andExpect(jsonPath("$.length()").value(1));
    send(delete("/api/v1/tasks/" + id), token, null).andExpect(status().isNoContent());
  }

  @Test
  void passwordCanOnlyBeResetWithTheEmailedCode() throws Exception {
    String email = newEmail();
    register(email);
    send(post("/api/v1/auth/password/forgot"), null, "{\"email\":\"%s\"}".formatted(email))
        .andExpect(status().isAccepted());
    var mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mailSender, timeout(5000)).send(mail.capture());
    String code = mail.getValue().getText().replaceAll("(?s).*code is (\\d{6}).*", "$1");

    send(post("/api/v1/auth/password/reset"), null, "{\"resetToken\":\"guess\",\"password\":\"Another1pass\"}")
        .andExpect(status().isBadRequest());
    String verify = "{\"email\":\"%s\",\"code\":\"%s\"}".formatted(email, code);
    String resetToken = read(send(post("/api/v1/auth/password/verify"), null, verify), "$.resetToken");
    String reset = "{\"resetToken\":\"%s\",\"password\":\"Another1pass\"}".formatted(resetToken);
    send(post("/api/v1/auth/password/reset"), null, reset).andExpect(status().isNoContent());
    send(post("/api/v1/auth/password/reset"), null, reset).andExpect(status().isBadRequest());
    send(post("/api/v1/auth/login"), null, "{\"email\":\"%s\",\"password\":\"Another1pass\"}".formatted(email))
        .andExpect(status().isOk());
  }

  @Test
  void codeIsLockedAfterFiveWrongGuesses() throws Exception {
    String email = newEmail();
    register(email);
    send(post("/api/v1/auth/password/forgot"), null, "{\"email\":\"%s\"}".formatted(email));
    var mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mailSender, timeout(5000)).send(mail.capture());
    String code = mail.getValue().getText().replaceAll("(?s).*code is (\\d{6}).*", "$1");
    String wrong = code.equals("000000") ? "111111" : "000000";
    String template = "{\"email\":\"%s\",\"code\":\"%s\"}";
    for (int i = 0; i < 5; i++) {
      send(post("/api/v1/auth/password/verify"), null, template.formatted(email, wrong))
          .andExpect(status().isBadRequest());
    }
    send(post("/api/v1/auth/password/verify"), null, template.formatted(email, code))
        .andExpect(status().isBadRequest());
    assertThat(code).hasSize(6);
  }
}
