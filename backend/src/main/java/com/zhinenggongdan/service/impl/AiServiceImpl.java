package com.zhinenggongdan.service.impl;

import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zhinenggongdan.dto.AiAnalysisResult;
import com.zhinenggongdan.entity.TicketType;
import com.zhinenggongdan.service.AiService;
import com.zhinenggongdan.service.ApiConfigService;
import com.zhinenggongdan.service.TicketTypeService;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
public class AiServiceImpl implements AiService {
    
    @Autowired
    private ApiConfigService apiConfigService;
    
    @Autowired
    private TicketTypeService ticketTypeService;
    
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();
    
    @Override
    public AiAnalysisResult analyzeText(String text, Long ticketTypeId) {
        String systemPrompt = buildSystemPrompt(ticketTypeId);
        String userPrompt = "请分析以下文本内容并提取工单信息：\n\n" + text;
        
        String response = callAiApi(systemPrompt, userPrompt, null);
        return parseAiResponse(response, text);
    }
    
    @Override
    public AiAnalysisResult analyzeImage(MultipartFile image, Long ticketTypeId) {
        String base64Image;
        try {
            base64Image = Base64.encode(image.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("图片编码失败: " + e.getMessage());
        }
        
        String systemPrompt = buildSystemPrompt(ticketTypeId);
        String userPrompt = "请识别图片中的文字内容，并分析提取工单信息。";
        
        String response = callAiApi(systemPrompt, userPrompt, base64Image);
        return parseAiResponse(response, "");
    }
    
    @Override
    public AiAnalysisResult analyzeImageWithText(MultipartFile image, String additionalText, Long ticketTypeId) {
        String base64Image;
        try {
            base64Image = Base64.encode(image.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("图片编码失败: " + e.getMessage());
        }
        
        String systemPrompt = buildSystemPrompt(ticketTypeId);
        String userPrompt = "请识别图片中的文字内容，并结合以下补充文本分析提取工单信息。补充文本：\n" + additionalText;
        
        String response = callAiApi(systemPrompt, userPrompt, base64Image);
        return parseAiResponse(response, additionalText);
    }
    
    private String buildSystemPrompt(Long ticketTypeId) {
        String typeInfo = "";
        if (ticketTypeId != null) {
            TicketType type = ticketTypeService.getById(ticketTypeId);
            if (type != null) {
                typeInfo = "工单类型：" + type.getTypeName() + "（" + type.getDescription() + "）";
            }
        }
        
        return "你是一个智能工单处理助手。请根据用户提供的内容（文本或图片），提取以下信息并以JSON格式返回：\n" +
                "1. title: 工单标题（简短概括）\n" +
                "2. content: 工单详细内容\n" +
                "3. customerName: 客户姓名（如果有）\n" +
                "4. customerPhone: 客户电话（如果有）\n" +
                "5. customerEmail: 客户邮箱（如果有）\n" +
                "6. customerAddress: 客户地址（如果有）\n" +
                "7. priority: 优先级（1低 2中 3高 4紧急）\n" +
                "8. aiAnalysis: AI分析结果，简要说明提取的信息\n" +
                "9. extractedText: 从图片或文本中提取的原始文字（如果是图片）\n\n" +
                typeInfo + "\n\n" +
                "请严格按照JSON格式返回，不要包含其他文字。如果某个字段没有信息，请设为null或空字符串。";
    }
    
    private String callAiApi(String systemPrompt, String userPrompt, String base64Image) {
        String apiKey = apiConfigService.getValue("zhipu_api_key");
        String baseUrl = apiConfigService.getValue("zhipu_base_url");
        
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("AI API密钥未配置");
        }
        
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "glm-4-flash");
            
            JSONArray messages = new JSONArray();
            
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);
            
            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            
            if (base64Image != null) {
                JSONArray contentArray = new JSONArray();
                
                JSONObject textObj = new JSONObject();
                textObj.put("type", "text");
                textObj.put("text", userPrompt);
                contentArray.add(textObj);
                
                JSONObject imageObj = new JSONObject();
                imageObj.put("type", "image_url");
                JSONObject imageUrlObj = new JSONObject();
                imageUrlObj.put("url", "data:image/jpeg;base64," + base64Image);
                imageObj.put("image_url", imageUrlObj);
                contentArray.add(imageObj);
                
                userMsg.put("content", contentArray);
            } else {
                userMsg.put("content", userPrompt);
            }
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 2000);
            
            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    requestBody.toJSONString()
            );
            
            Request request = new Request.Builder()
                    .url(baseUrl + "/chat/completions")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    throw new RuntimeException("AI API调用失败: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                JSONObject jsonResponse = JSON.parseObject(responseBody);
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject firstChoice = choices.getJSONObject(0);
                    JSONObject message = firstChoice.getJSONObject("message");
                    return message.getString("content");
                }
                throw new RuntimeException("AI API返回格式错误");
            }
        } catch (Exception e) {
            throw new RuntimeException("AI分析失败: " + e.getMessage(), e);
        }
    }
    
    private AiAnalysisResult parseAiResponse(String response, String originalText) {
        AiAnalysisResult result = new AiAnalysisResult();
        
        try {
            String jsonStr = extractJson(response);
            JSONObject json = JSON.parseObject(jsonStr);
            
            result.setTitle(json.getString("title"));
            result.setContent(json.getString("content"));
            result.setCustomerName(json.getString("customerName"));
            result.setCustomerPhone(json.getString("customerPhone"));
            result.setCustomerEmail(json.getString("customerEmail"));
            result.setCustomerAddress(json.getString("customerAddress"));
            result.setAiAnalysis(json.getString("aiAnalysis"));
            result.setExtractedText(json.getString("extractedText"));
            
            if (json.containsKey("priority")) {
                try {
                    result.setPriority(json.getInteger("priority"));
                } catch (Exception e) {
                    result.setPriority(2);
                }
            } else {
                result.setPriority(2);
            }
            
        } catch (Exception e) {
            result.setTitle("自动解析的工单");
            result.setContent(originalText != null ? originalText : response);
            result.setPriority(2);
            result.setAiAnalysis("AI解析结果格式异常，已使用原始内容");
        }
        
        if (result.getTitle() == null || result.getTitle().isEmpty()) {
            result.setTitle("工单-" + System.currentTimeMillis());
        }
        if (result.getContent() == null || result.getContent().isEmpty()) {
            result.setContent(originalText != null ? originalText : response);
        }
        if (result.getPriority() == null) {
            result.setPriority(2);
        }
        
        return result;
    }
    
    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start != -1 && end != -1 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
