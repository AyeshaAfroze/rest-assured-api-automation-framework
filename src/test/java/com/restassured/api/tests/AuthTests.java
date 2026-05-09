package com.restassured.api.tests;

import com.restassured.api.base.TestConfig;
import com.restassured.api.clients.AuthClient;
import com.restassured.api.models.AuthRequest;
import io.qameta.allure.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("API Automation")
@Feature("Authentication")
class AuthTests {
    private final AuthClient authClient = new AuthClient();

    @Test
    @Tag("smoke")
    @Story("Create valid authentication token")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateTokenWithValidCredentials() {
        var response = authClient.createToken(new AuthRequest(
                TestConfig.adminUsername(),
                TestConfig.adminPassword()
        ));

        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("token"), not(blankOrNullString()));
    }

    @Test
    @Tag("regression")
    @Story("Reject invalid credentials")
    @Severity(SeverityLevel.NORMAL)
    void shouldRejectInvalidCredentials() {
        var response = authClient.createToken(new AuthRequest("wrong-user", "wrong-password"));

        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("reason"), equalTo("Bad credentials"));
    }
}
