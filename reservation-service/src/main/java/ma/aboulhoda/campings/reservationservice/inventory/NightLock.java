package ma.aboulhoda.campings.reservationservice.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * A unit taken for one night by one reservation. Unique per (unit, night).
 */
@Entity
@Table(name = "night_lock", uniqueConstraints = @UniqueConstraint(name = "uk_night_lock_unit_night", columnNames = {"unit_id", "night"}))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NightLock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String unitId;
    private LocalDate night;
    private String reservationId;
}
