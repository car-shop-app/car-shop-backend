package com.packt.CarDatabase;

import com.jayway.jsonpath.JsonPath;
import com.packt.CarDatabase.domain.AppUser;
import com.packt.CarDatabase.repository.AppUserRepository;
import com.packt.CarDatabase.repository.RefreshTokenRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    private static final String REFRESH_COOKIE = "refresh_token";
    private static final String XHR_HEADER = "X-Requested-With";
    private static final String XHR_VALUE = "XMLHttpRequest";
    private static final String MISSING_CAR = "/api/cars/999999";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        refreshTokenRepository.deleteAll();
        appUserRepository.deleteAll();
        saveUser("admin", "admin-pass", "ADMIN");
        saveUser("user", "user-pass", "USER");
    }

    @Test
    @DisplayName("Login returns the access token in the body and the refresh token only as an httpOnly cookie")
    void loginReturnsAccessTokenAndHttpOnlyRefreshCookie() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest("admin", "admin-pass"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.username").value("admin"))
                .andExpect(jsonPath("$.user.authorities[0]").value("ROLE_ADMIN"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andReturn();

        assertThat(refreshSetCookieHeader(result))
                .contains("HttpOnly", "SameSite=Strict", "Path=/auth");
    }

    @Test
    @DisplayName("Login with a wrong password is rejected with 401")
    void loginWithWrongPasswordIsUnauthorized() throws Exception {
        mockMvc.perform(loginRequest("admin", "wrong-password"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Refresh issues a new access token and rotates the refresh cookie")
    void refreshRotatesTheRefreshToken() throws Exception {
        MvcResult login = mockMvc.perform(loginRequest("admin", "admin-pass"))
                .andExpect(status().isOk())
                .andReturn();
        String oldCookie = refreshCookieValue(login);

        MvcResult refreshed = mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie(REFRESH_COOKIE, oldCookie))
                        .header(XHR_HEADER, XHR_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.username").value("admin"))
                .andReturn();

        assertThat(refreshCookieValue(refreshed)).isNotEqualTo(oldCookie);
    }

    @Test
    @DisplayName("Refresh without the X-Requested-With header is forbidden")
    void refreshWithoutRequestedWithHeaderIsForbidden() throws Exception {
        MvcResult login = mockMvc.perform(loginRequest("admin", "admin-pass"))
                .andExpect(status().isOk())
                .andReturn();

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie(REFRESH_COOKIE, refreshCookieValue(login))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Refresh without a cookie is unauthorized")
    void refreshWithoutCookieIsUnauthorized() throws Exception {
        mockMvc.perform(post("/auth/refresh")
                        .header(XHR_HEADER, XHR_VALUE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Logout clears the cookie and the old refresh token stops working")
    void logoutRevokesTheRefreshToken() throws Exception {
        MvcResult login = mockMvc.perform(loginRequest("admin", "admin-pass"))
                .andExpect(status().isOk())
                .andReturn();
        String cookie = refreshCookieValue(login);

        MvcResult logout = mockMvc.perform(post("/auth/logout")
                        .cookie(new Cookie(REFRESH_COOKIE, cookie))
                        .header(XHR_HEADER, XHR_VALUE))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(refreshSetCookieHeader(logout)).contains("Max-Age=0");

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie(REFRESH_COOKIE, cookie))
                        .header(XHR_HEADER, XHR_VALUE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Protected endpoints need a valid access token")
    void protectedEndpointsRequireAValidToken() throws Exception {
        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/cars")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());

        String adminToken = accessTokenOf(login("admin", "admin-pass"));
        mockMvc.perform(get("/api/cars")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("A normal user cannot update or delete cars, an admin can")
    void onlyAdminsCanUpdateOrDeleteCars() throws Exception {
        String userToken = accessTokenOf(login("user", "user-pass"));

        mockMvc.perform(delete(MISSING_CAR)
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(put(MISSING_CAR)
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // 404 (not 403) means the admin was allowed through; the car simply does not exist.
        String adminToken = accessTokenOf(login("admin", "admin-pass"));
        mockMvc.perform(delete(MISSING_CAR)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("/auth/me returns the logged-in user and their authorities")
    void meReturnsTheLoggedInUser() throws Exception {
        String token = accessTokenOf(login("user", "user-pass"));

        mockMvc.perform(get("/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.authorities[0]").value("ROLE_USER"));
    }

    // ---- helpers ---------------------------------------------------------------------

    private void saveUser(String username, String rawPassword, String role) {
        AppUser appUser = new AppUser();
        appUser.setUsername(username);
        appUser.setPassword(passwordEncoder.encode(rawPassword));
        appUser.setRole(role);
        appUserRepository.save(appUser);
    }

    private MockHttpServletRequestBuilder loginRequest(String username, String password) {
        return post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
    }

    private MvcResult login(String username, String password) throws Exception {
        return mockMvc.perform(loginRequest(username, password))
                .andExpect(status().isOk())
                .andReturn();
    }

    private String accessTokenOf(MvcResult result) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String refreshSetCookieHeader(MvcResult result) {
        return result.getResponse().getHeaders(HttpHeaders.SET_COOKIE).stream()
                .filter(header -> header.startsWith(REFRESH_COOKIE + "="))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No refresh_token Set-Cookie header was sent"));
    }

    private String refreshCookieValue(MvcResult result) {
        String header = refreshSetCookieHeader(result);
        return header.substring(REFRESH_COOKIE.length() + 1).split(";", 2)[0];
    }
}