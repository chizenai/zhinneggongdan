package com.zhinenggongdan.controller;

import com.zhinenggongdan.common.Result;
import com.zhinenggongdan.dto.AiAnalysisResult;
import com.zhinenggongdan.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    
    @Autowired
    private AiService aiService;
    
    @PostMapping("/analyze-text")
    public Result<AiAnalysisResult> analyzeText(
            @RequestParam String text,
            @RequestParam(required = false) Long ticketTypeId) {
        
        AiAnalysisResult result = aiService.analyzeText(text, ticketTypeId);
        return Result.success(result);
    }
    
    @PostMapping("/analyze-image")
    public Result<AiAnalysisResult> analyzeImage(
            @RequestParam("image") MultipartFile image,
            @RequestParam(required = false) Long ticketTypeId) {
        
        AiAnalysisResult result = aiService.analyzeImage(image, ticketTypeId);
        return Result.success(result);
    }
    
    @PostMapping("/analyze-image-with-text")
    public Result<AiAnalysisResult> analyzeImageWithText(
            @RequestParam("image") MultipartFile image,
            @RequestParam(required = false) String additionalText,
            @RequestParam(required = false) Long ticketTypeId) {
        
        AiAnalysisResult result = aiService.analyzeImageWithText(image, additionalText, ticketTypeId);
        return Result.success(result);
    }
}
