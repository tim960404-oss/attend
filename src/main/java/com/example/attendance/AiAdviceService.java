package com.example.attendance;

import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiAdviceService {

    private static final String GEMINI_URL =
     "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public String generateAdvice(AnalysisResult result) {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            return "未設定 GEMINI_API_KEY，無法產生AI建議。";
        }

        String prompt = String.format(
            "學生 %s 的出缺勤記錄：總記錄數 %d 次，缺席 %d 次，缺席率 %.1f%%，風險分類為「%s」。" +
            "請用繁體中文寫一段不超過50字的建議給老師，說明是否需要關注這位學生。",
            result.getName(), result.getTotalRecords(), result.getAbsentCount(),
            result.getAbsentRate() * 100, result.getRiskLevel()
        );

        Map<String, Object> body = Map.of(
            "contents", new Object[] {
                Map.of("parts", new Object[] { Map.of("text", prompt) })
            }
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            String url = GEMINI_URL + "?key=" + apiKey;
            String response = restTemplate.postForObject(url, request, String.class);
            JsonNode root = mapper.readTree(response);
            return root.path("candidates").get(0)
                       .path("content").path("parts").get(0)
                       .path("text").asText("(無回應內容)");
        } catch (Exception e) {
            return "AI建議產生失敗: " + e.getMessage();
        }
    }
}