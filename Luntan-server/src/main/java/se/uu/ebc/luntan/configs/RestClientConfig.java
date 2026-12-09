package se.uu.ebc.luntan.configs;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import se.uu.ebc.luntan.util.RequestSigningInterceptor;
import org.springframework.http.MediaType;

@Configuration
@Slf4j
public class RestClientConfig {

    @Bean
    public RestClient signedRestClient(
            RestClient.Builder builder,
            @Value("${webhook.internal.secret}") String secretKey,
            @Value("${bp.webhook.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .requestInterceptor(new RequestSigningInterceptor(secretKey))
                .build();
    }
}
