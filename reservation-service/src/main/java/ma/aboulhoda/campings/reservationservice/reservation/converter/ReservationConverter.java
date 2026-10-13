package ma.aboulhoda.campings.reservationservice.reservation.converter;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.reservationservice.reservation.Reservation;
import ma.aboulhoda.campings.reservationservice.reservation.dto.request.ReservationCreateRequestDto;
import ma.aboulhoda.campings.reservationservice.reservation.dto.response.ReservationDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class ReservationConverter {

    public Reservation convert(ReservationCreateRequestDto dto) {
        Reservation reservation = new Reservation();
        BeanUtils.copyProperties(dto, reservation);
        return reservation;
    }

    public ReservationDto convert(Reservation reservation) {
        ReservationDto dto = new ReservationDto();
        BeanUtils.copyProperties(reservation, dto);
        dto.setNights(reservation.getNights());
        return dto;
    }

    public ReservationInternalDto toInternal(Reservation reservation) {
        ReservationInternalDto dto = new ReservationInternalDto();
        BeanUtils.copyProperties(reservation, dto, "status");
        dto.setStatus(reservation.getStatus().name());
        return dto;
    }
}
