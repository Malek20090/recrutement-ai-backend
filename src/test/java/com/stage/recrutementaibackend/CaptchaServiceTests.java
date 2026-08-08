package com.stage.recrutementaibackend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stage.recrutementaibackend.exception.BusinessException;
import com.stage.recrutementaibackend.service.CaptchaService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CaptchaServiceTests {

    @Test
    void invalidCaptchaIsRejected() {
        CaptchaService captchaService = new CaptchaService(
                new ObjectMapper(),
                new MockEnvironment(),
                true,
                false,
                "test-secret",
                "http://127.0.0.1:9/recaptcha",
                0.5
        );

        assertThatThrownBy(() -> captchaService.verifyRegisterToken("invalid-token"))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> assertThat(((BusinessException) exception).getErrorCode())
                        .isEqualTo("CAPTCHA_INVALID"));
    }
}
