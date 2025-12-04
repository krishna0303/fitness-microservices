package com.fitness.activityservice.services;


import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ValidateUserService {
    private final WebClient userServiceWebCLient;

    public Boolean validateUser(String userId){
        log.info("Calling validate user {}",userId);
        try{
            return userServiceWebCLient.get()
                    .uri("/api/users/{userId}/validate",userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block();
        }
        catch(WebClientException e){
            e.printStackTrace();
        }
        return false;

    }
}
