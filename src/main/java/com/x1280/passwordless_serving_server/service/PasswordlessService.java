package com.x1280.passwordless_serving_server.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.x1280.passwordless_serving_server.constant.PasswordlessApiUrl;
import com.x1280.passwordless_serving_server.dto.response.*;
import com.x1280.passwordless_serving_server.util.AESUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Service
public class PasswordlessService {

    private final RestClient restClient;
    private final String serverKey;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PasswordlessService(@Value("${x1280.baseUrl}") String baseUrl,
                               @Value("${x1280.serverKey}") String serverKey) {
        this.serverKey = serverKey;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Server-Key", serverKey)
                .build();
    }

    // Helper method for API calls
    private <T> ApiResponse<T> postForPasswordlessResponse(String uri, Object body, Class<T> dataType) {
        try {
            String jsonResponse = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            return objectMapper.readValue(
                jsonResponse,
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, dataType)
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response", e);
        }
    }

    // Helper method for API calls
    private String postForString(String uri, Object body) {
        return restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    public ApiResponse<StatusResponse> isAp(String userId) {
        return postForPasswordlessResponse(
                PasswordlessApiUrl.IS_AP.getPath(),
                "userId=" + userId,
                StatusResponse.class
        );
    }

    public ApiResponse<JoinResponse> joinAp(String userId) {
        return postForPasswordlessResponse(
                PasswordlessApiUrl.JOIN_AP.getPath(),
                "userId=" + userId,
                JoinResponse.class
        );
    }

    public ApiResponse<TokenResponse> getToken(String userId) {
        return postForPasswordlessResponse(
            PasswordlessApiUrl.GET_TOKEN.getPath(),
            "userId=" + userId,
            TokenResponse.class
        );
    }

    public ApiResponse<LoginTriggerResponse> getSp(String userId, String clientIp) {
        try {
            // 1. Get Encrypted Token
            ApiResponse<TokenResponse> tokenResponse = getToken(userId);

            // Check if token exists in response
            if (tokenResponse.getData() == null || tokenResponse.getData().getToken() == null) {
                return ApiResponse.error("Token not found in response");
            }
            String encryptedToken = tokenResponse.getData().getToken();

            // 2. Decrypt Token
            String decryptedToken = AESUtil.decryptAES(encryptedToken, serverKey);

            // 3. Generate Session and Random values
            String sessionId = System.currentTimeMillis() + "_sessionId";
            String random = UUID.randomUUID().toString();

            // 4. Build form-urlencoded body
            String requestBody = "userId=" + userId +
                    "&token=" + decryptedToken +
                    "&random=" + random +
                    "&sessionId=" + sessionId +
                    "&clientIp=" + clientIp +
                    "&password=";

            // 5. Call getSp with form-urlencoded body
            ApiResponse<LoginTriggerResponse> response = postForPasswordlessResponse(
                PasswordlessApiUrl.GET_SP.getPath(),
                requestBody,
                LoginTriggerResponse.class
            );
            response.getData().setSessionId(sessionId);

            return response;

        } catch (Exception e) {
            return ApiResponse.error("Internal Error: " + e.getMessage());
        }
    }

    public ApiResponse<ResultResponse> checkResult(String userId, String sessionId) {
        return postForPasswordlessResponse(
                PasswordlessApiUrl.CHECK_RESULT.getPath(),
                "userId=" + userId + "&sessionId=" + sessionId,
                ResultResponse.class
        );
    }

    public ApiResponse<Object> cancel(String userId, String sessionId) {
        return postForPasswordlessResponse(
            PasswordlessApiUrl.CANCEL.getPath(),
            "userId=" + userId + "&sessionId=" + sessionId,
                Object.class
        );
    }

    public ApiResponse<Object> withdrawalAp(String userId) {
        return postForPasswordlessResponse(
                PasswordlessApiUrl.WITHDRAWAL_AP.getPath(),
                "userId=" + userId,
                Object.class
        );
    }
}
