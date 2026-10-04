package ma.aboulhoda.campings.apigateway.system;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class FallbackWeb {

    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("flag", false);
        body.put("code", HttpStatus.SERVICE_UNAVAILABLE.value());
        body.put("message", "The service is currently unavailable. Please try again later.");
        body.put("data", null);
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body));
    }
}
