package ma.aboulhoda.campings.common.client.userservice;

import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "user-service", contextId = "userServiceClient")
public interface UserServiceClient {
    @GetMapping("/internal/users")
    @CircuitBreaker(name = "user", fallbackMethod = "findByIdsFallback")
    Result<List<UserInternalDto>> findByIds(@RequestParam List<String> ids);

    default Result<List<UserInternalDto>> findByIdsFallback(List<String> ids, Throwable throwable) {
        return new Result<>(false, StatusCode.SERVICE_UNAVAILABLE, throwable.getMessage(), List.of());
    }
}
