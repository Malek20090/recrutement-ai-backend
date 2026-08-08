package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.WebAuthnDtos;
import com.stage.recrutementaibackend.service.WebAuthnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/webauthn")
public class WebAuthnController {

    private final WebAuthnService webAuthnService;

    public WebAuthnController(WebAuthnService webAuthnService) {
        this.webAuthnService = webAuthnService;
    }

    @PostMapping("/register/options")
    public WebAuthnDtos.OptionsResponse registerOptions(
            @Valid @RequestBody WebAuthnDtos.OptionsRequest request
    ) {
        return webAuthnService.createOptions(request, "REGISTER");
    }

    @PostMapping("/register/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registerVerify(@Valid @RequestBody WebAuthnDtos.VerifyRequest request) {
        webAuthnService.verify(request, "REGISTER");
    }

    @PostMapping("/authenticate/options")
    public WebAuthnDtos.OptionsResponse authenticateOptions(
            @Valid @RequestBody WebAuthnDtos.OptionsRequest request
    ) {
        return webAuthnService.createOptions(request, "AUTHENTICATE");
    }

    @PostMapping("/authenticate/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void authenticateVerify(@Valid @RequestBody WebAuthnDtos.VerifyRequest request) {
        webAuthnService.verify(request, "AUTHENTICATE");
    }
}
