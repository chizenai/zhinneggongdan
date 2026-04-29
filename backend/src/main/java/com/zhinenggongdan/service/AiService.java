package com.zhinenggongdan.service;

import com.zhinenggongdan.dto.AiAnalysisResult;
import org.springframework.web.multipart.MultipartFile;

public interface AiService {
    
    AiAnalysisResult analyzeText(String text, Long ticketTypeId);
    
    AiAnalysisResult analyzeImage(MultipartFile image, Long ticketTypeId);
    
    AiAnalysisResult analyzeImageWithText(MultipartFile image, String additionalText, Long ticketTypeId);
}
