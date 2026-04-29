package com.zhinenggongdan.dto;

import lombok.Data;

@Data
public class AiAnalysisResult {
    
    private String title;
    
    private String content;
    
    private String customerName;
    
    private String customerPhone;
    
    private String customerEmail;
    
    private String customerAddress;
    
    private Integer priority;
    
    private String aiAnalysis;
    
    private String extractedText;
}
