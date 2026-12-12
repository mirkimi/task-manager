package com.project.tms.filter;

import org.junit.jupiter.api.Test;

import static com.project.tms.filter.RequestResponseLoggingFilter.MASK;
import static com.project.tms.filter.RequestResponseLoggingFilter.maskBody;
import static com.project.tms.filter.RequestResponseLoggingFilter.maskHeader;
import static org.assertj.core.api.Assertions.assertThat;

class RequestResponseLoggingFilterTest {

    @Test
    void loginPasswordIsMasked() {
        String body = "{\"username\":\"alice\",\"password\":\"s3cret!\"}";

        assertThat(maskBody(body)).isEqualTo("{\"username\":\"alice\",\"password\":\"" + MASK + "\"}");
    }

    @Test
    void tokenInLoginResponseIsMasked() {
        String body = "{\"data\":{\"token\":\"eyJhbGciOi.abc.def\",\"expiresIn\":3600},\"status\":\"success\"}";

        String masked = maskBody(body);

        assertThat(masked).doesNotContain("eyJhbGciOi");
        assertThat(masked).contains("\"token\":\"" + MASK + "\"", "\"expiresIn\":3600", "\"status\":\"success\"");
    }

    @Test
    void fieldNameMatchIsCaseInsensitiveAndCoversVariants() {
        String body = "{\"Password\" : \"a\", \"refreshToken\":\"b\", \"clientSecret\":\"c\", \"newPasswd\":\"d\"}";

        assertThat(maskBody(body)).doesNotContain("\"a\"", "\"b\"", "\"c\"", "\"d\"");
    }

    @Test
    void escapedQuotesInsideValueAreMaskedToo() {
        String body = "{\"password\":\"ab\\\"cd\",\"title\":\"keep\"}";

        assertThat(maskBody(body)).isEqualTo("{\"password\":\"" + MASK + "\",\"title\":\"keep\"}");
    }

    @Test
    void valueCutOffByLogLimitIsMasked() {
        String truncated = "{\"username\":\"alice\",\"password\":\"s3cr";

        assertThat(maskBody(truncated)).doesNotContain("s3cr");
    }

    @Test
    void otherFieldsAreUntouched() {
        String body = "{\"title\":\"Review Code\",\"description\":\"no secrets here\"}";

        assertThat(maskBody(body)).isEqualTo(body);
    }

    @Test
    void authorizationHeaderKeepsSchemeOnly() {
        assertThat(maskHeader("Authorization", "Bearer eyJhbGciOi.abc.def")).isEqualTo("Bearer " + MASK);
        assertThat(maskHeader("authorization", "Basic YWxpY2U6c2VjcmV0")).isEqualTo("Basic " + MASK);
    }

    @Test
    void cookieHeadersAreFullyMasked() {
        assertThat(maskHeader("Cookie", "JSESSIONID=abc123")).isEqualTo(MASK);
        assertThat(maskHeader("Set-Cookie", "JSESSIONID=abc123; HttpOnly")).isEqualTo(MASK);
    }

    @Test
    void ordinaryHeadersAreUntouched() {
        assertThat(maskHeader("Content-Type", "application/json")).isEqualTo("application/json");
    }
}
