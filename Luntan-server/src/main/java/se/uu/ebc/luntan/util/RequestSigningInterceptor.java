package se.uu.ebc.luntan.util;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import se.uu.ebc.util.HmacUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RequestSigningInterceptor implements ClientHttpRequestInterceptor {

    private final String secretKey;

    public RequestSigningInterceptor(String secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution) throws IOException {

        // 1. Gather the components required by your signing specification
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
//        String payload = new String(body, StandardCharsets.UTF_8);

        // 2. Build the canonical string to sign
//        String dataToSign = timestamp + "." + payload;

        // 3. Generate the cryptographic signature (e.g., HMAC-SHA256)
        String signature = HmacUtils.computeHmacSha256(timestamp, body, secretKey);

        // 4. Mutate headers before sending
        request.getHeaders().add("X-Webhook-Timestamp", timestamp);
        request.getHeaders().add("X-Webhook-Signature", signature);

log.debug("Intercepting with secret {}, timestamp {} and signature {}", secretKey, timestamp,signature);

        // 5. Continue execution with the signed headers and original body
        return execution.execute(request, body);
    }

}
