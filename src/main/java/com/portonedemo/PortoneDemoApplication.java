package com.portonedemo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@SpringBootApplication
public class PortoneDemoApplication {

    @Getter
    @Setter
    public static class GivenByBrowser {
        private String storeId;
        private String paymentId;
        private String channelKey;
        private String orderName;
        private Long totalAmount;

        private String fullName;
        private String phoneNumber;
        private String email;
    }

    @RestController
    public static class SimpleController {
        @Value("${port-one-secret}")
        private String portOneSecretKey;

        private final RestClient client = RestClient.create();

        @PostMapping("결제_단건_조회")
        public ResponseEntity<RestResponse> 결제_단건_조회(@RequestBody GivenByBrowser dto) {
            String uri = "https://api.portone.io/payments/" + dto.getPaymentId();
            RestResponse res = makeRequest(
                    uri,
                    HttpMethod.GET,
                    null
            );
            return ResponseEntity.ok().body(res);
        }

        @PostMapping("결제_다건_조회")
        public ResponseEntity<RestResponse> 결제_다건_조회(@RequestBody GivenByBrowser dto) {
            String uri = "https://api.portone.io/payments";
            RestResponse res = makeRequest(
                    uri,
                    HttpMethod.GET,
                    null
            );
            return ResponseEntity.ok().body(res);
        }

        @PostMapping("결제_취소")
        public ResponseEntity<RestResponse> 결제_취소(@RequestBody GivenByBrowser dto) {
            // TODO: 이상하게 reason, 한글이 깨져보이네요...
            String uri = "https://api.portone.io/payments/" + dto.getPaymentId() + "/cancel";
            RestResponse res = makeRequest(
                    uri,
                    HttpMethod.POST,
                    """
                    {
                        "reason" : "님들한테 돈주기 싫어요."
                    }
                    """
            );
            return ResponseEntity.ok().body(res);
        }

        private RestResponse makeRequest(
                String requestUri,
                HttpMethod requestMethod,
                String requestBody
        ) {
            var toReq = client.method(requestMethod)
                    .uri(requestUri);
            if (requestBody != null) {
                toReq = toReq.body(requestBody);
            }

            return toReq
                .header("Authorization", "PortOne " + portOneSecretKey) // api 정보
                .exchange((req, res)->{
                    HttpStatus status = HttpStatus.valueOf(res.getStatusCode().value());
                    String body = res.bodyTo(String.class);

                    return new RestResponse(
                            requestUri,
                            requestMethod.toString(),
                            requestBody,
                            status,
                            body
                    );
                });
        }
    }

    @Getter
    @RequiredArgsConstructor
    public static class RestResponse {
        private final String requestUri;
        private final String requestMethod;
        private final String requestBody;

        private final HttpStatus responseStatus;
        private final String responseBody;
    }

    public static String formatJson(String str) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Object json = mapper.readValue(str, Object.class);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            return str;
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(PortoneDemoApplication.class, args);
    }
}
