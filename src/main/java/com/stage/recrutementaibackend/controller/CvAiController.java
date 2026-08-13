package com.stage.recrutementaibackend.controller;

import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiAnalyzeRequest;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiAnalyzeResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiBulletsRequest;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiBulletsResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiRewriteRequest;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiRewriteResponse;
import com.stage.recrutementaibackend.dto.CvAiDtos.CvAiSummaryResponse;
import com.stage.recrutementaibackend.service.CvAiService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cv/ai")
public class CvAiController {

    private final CvAiService cvAiService;

    public CvAiController(CvAiService cvAiService) {
        this.cvAiService = cvAiService;
    }

    @PostMapping("/analyze")
    public CvAiAnalyzeResponse analyze(
            Authentication authentication,
            @RequestBody CvAiAnalyzeRequest request
    ) {
        return cvAiService.analyze(currentUserId(authentication), request.getText(), request.getHistory());
    }

    @PostMapping("/rewrite")
    public CvAiRewriteResponse rewrite(@RequestBody CvAiRewriteRequest request) {
        return cvAiService.rewrite(request.getText(), request.getContext());
    }

    @PostMapping("/bullets")
    public CvAiBulletsResponse bullets(@RequestBody CvAiBulletsRequest request) {
        return cvAiService.generateBullets(
                request.getPoste(),
                request.getEntreprise(),
                request.getDescription()
        );
    }

    @PostMapping("/summary")
    public CvAiSummaryResponse summary(Authentication authentication) {
        return cvAiService.generateSummary(currentUserId(authentication));
    }

    private Long currentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }
}
