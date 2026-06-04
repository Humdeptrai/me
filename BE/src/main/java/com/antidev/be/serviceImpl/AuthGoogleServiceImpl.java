package com.antidev.be.serviceImpl;

import com.antidev.be.dto.response.auth.LoginGoogleResponse;
import com.antidev.be.properties.ClientProperties;
import com.antidev.be.service.AuthGoogleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthGoogleServiceImpl implements AuthGoogleService {

    private final WebClient webClient = WebClient.create();
    private final ClientProperties clientProperties;

    @Override
    public LoginGoogleResponse authenticate(String code) {
        String redirectUri = "postmessage";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("code", code);
        formData.add("client_id", clientProperties.getId());
        formData.add("client_secret", clientProperties.getSecret());
        formData.add("redirect_uri", redirectUri);
        formData.add("grant_type", "authorization_code");

        try {
            // Step 1: Get Access Token from Google
            Map response = webClient.post()
                    .uri("https://oauth2.googleapis.com/token")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String accessToken = (String) response.get("access_token");

            // Step 2: Get User Info from Google
            return webClient.get()
                    .uri("https://www.googleapis.com/oauth2/v1/userinfo?alt=json&access_token=" + accessToken)
                    .retrieve()
                    .bodyToMono(LoginGoogleResponse.class)
                    .block();

        } catch (WebClientResponseException e) {
            log.error("GOOGLE ERROR STATUS: {}", e.getStatusCode());
            log.error("GOOGLE ERROR BODY: {}", e.getResponseBodyAsString());
            throw e;
        } catch (Exception ex) {
            log.error("UNKNOWN ERROR: ", ex);
            throw new RuntimeException(ex);
        }
    }
}
