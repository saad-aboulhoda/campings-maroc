package ma.aboulhoda.campings.common.client.reservationservice;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@FeignClient(value = "reservation-service", contextId = "reservationServiceClient")
public interface ReservationServiceClient {
    @GetMapping("/internal/reservations/{id}")
    @CircuitBreaker(name = "reservation", fallbackMethod = "findByIdFallback")
    Result<ReservationInternalDto> findById(@PathVariable String id);

    @GetMapping("/internal/reservations/booked-units")
    @CircuitBreaker(name = "reservation", fallbackMethod = "findBookedUnitIdsFallback")
    Result<Set<String>> findBookedUnitIds(@RequestParam List<String> unitIds,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut);

    default Result<ReservationInternalDto> findByIdFallback(String id, FeignException.NotFound notFound) {
        return new Result<>(false, StatusCode.NOT_FOUND, "The reservation was not found.", null);
    }

    default Result<ReservationInternalDto> findByIdFallback(String id, Throwable throwable) {
        return new Result<>(false, StatusCode.SERVICE_UNAVAILABLE, throwable.getMessage(), null);
    }

    default Result<Set<String>> findBookedUnitIdsFallback(List<String> unitIds, LocalDate checkIn, LocalDate checkOut, Throwable throwable) {
        return new Result<>(false, StatusCode.SERVICE_UNAVAILABLE, throwable.getMessage(), null);
    }
}
