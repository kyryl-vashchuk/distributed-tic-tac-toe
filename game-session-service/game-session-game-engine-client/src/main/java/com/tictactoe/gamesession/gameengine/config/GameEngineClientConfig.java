package com.tictactoe.gamesession.gameengine.config;

import com.tictactoe.gamesession.gameengine.utils.GameEngineRetryClassifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.retry.policy.ExceptionClassifierRetryPolicy;
import org.springframework.retry.policy.NeverRetryPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class GameEngineClientConfig {

    @Bean
    public RestTemplate restTemplate(@Value("${game-engine.http.connect-timeout:PT1S}") Duration connectTimeout,
                                     @Value("${game-engine.http.read-timeout:PT2S}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Math.toIntExact(connectTimeout.toMillis()));
        requestFactory.setReadTimeout(Math.toIntExact(readTimeout.toMillis()));
        return new RestTemplate(requestFactory);
    }

    @Bean
    public RetryTemplate gameEngineRetryTemplate(@Value("${game-engine.retry.max-attempts:3}") int maxAttempts,
                                                 @Value("${game-engine.retry.backoff-ms:200}") long backoffMs) {
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(maxAttempts);
        NeverRetryPolicy neverRetryPolicy = new NeverRetryPolicy();
        ExceptionClassifierRetryPolicy classifierPolicy = new ExceptionClassifierRetryPolicy();
        classifierPolicy.setExceptionClassifier(throwable ->
                GameEngineRetryClassifier.isRetryable(throwable) ? retryPolicy : neverRetryPolicy);

        FixedBackOffPolicy backOffPolicy = new FixedBackOffPolicy();
        backOffPolicy.setBackOffPeriod(backoffMs);

        RetryTemplate retryTemplate = new RetryTemplate();
        retryTemplate.setRetryPolicy(classifierPolicy);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        return retryTemplate;
    }
}
