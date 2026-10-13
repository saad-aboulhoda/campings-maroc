package ma.aboulhoda.campings.reservationservice.reservation.util;

public enum ReservationStatus {
    /** Nights are held until expiresAt while the camper pays. */
    PENDING_PAYMENT,
    CONFIRMED,
    CANCELLED,
    /** Not paid in time; the nights were released. */
    EXPIRED;

    public boolean holdsNights() {
        return this == PENDING_PAYMENT || this == CONFIRMED;
    }
}
