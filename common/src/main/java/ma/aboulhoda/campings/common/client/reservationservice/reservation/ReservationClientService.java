package ma.aboulhoda.campings.common.client.reservationservice.reservation;

import ma.aboulhoda.campings.common.client.reservationservice.ReservationServiceClient;
import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.common.system.exception.ServiceUnavailableException;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservationClientService {
    private final ReservationServiceClient reservationClient;

    public ReservationInternalDto findById(String reservationId) {
        Result<ReservationInternalDto> result = reservationClient.findById(reservationId);
        if (result.getCode() == StatusCode.SERVICE_UNAVAILABLE) {
            throw new ServiceUnavailableException("The reservation service is unavailable, please try again later.");
        }
        if (result.getData() == null) {
            throw new ResourceNotFoundException("The reservation was not found.");
        }
        return result.getData();
    }

    /**
     * Returns the units that already have a booking overlapping the given stay.
     * Fails closed: if the reservation service is down, availability cannot be promised.
     */
    public Set<String> findBookedUnitIds(List<String> unitIds, LocalDate checkIn, LocalDate checkOut) {
        if (unitIds.isEmpty()) {
            return Set.of();
        }
        Result<Set<String>> result = reservationClient.findBookedUnitIds(unitIds, checkIn, checkOut);
        if (result.getData() == null) {
            throw new ServiceUnavailableException("Availability is temporarily unavailable, please try again later.");
        }
        return result.getData();
    }
}
