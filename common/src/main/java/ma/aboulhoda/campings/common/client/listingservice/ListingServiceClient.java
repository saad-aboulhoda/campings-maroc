package ma.aboulhoda.campings.common.client.listingservice;

import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value = "listing-service", contextId = "listingServiceClient")
public interface ListingServiceClient {
    @GetMapping("/internal/units/{id}")
    @CircuitBreaker(name = "listing", fallbackMethod = "findUnitByIdFallback")
    Result<UnitInternalDto> findUnitById(@PathVariable String id);

    default Result<UnitInternalDto> findUnitByIdFallback(String id, FeignException.NotFound notFound) {
        return new Result<>(false, StatusCode.NOT_FOUND, "The unit was not found.", null);
    }

    default Result<UnitInternalDto> findUnitByIdFallback(String id, Throwable throwable) {
        return new Result<>(false, StatusCode.SERVICE_UNAVAILABLE, throwable.getMessage(), null);
    }
}
