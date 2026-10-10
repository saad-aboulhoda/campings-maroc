package ma.aboulhoda.campings.listingservice.unit;

import ma.aboulhoda.campings.listingservice.campsite.Campsite;
import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One bookable place on a campsite: a pitch, a bungalow or a glamping tent. A unit holds one booking per night.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Unit {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Campsite campsite;
    private String name;
    @Enumerated(EnumType.STRING)
    private UnitType type;
    private int capacity;
    @Column(precision = 10, scale = 2)
    private BigDecimal nightlyPrice;
    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** True when the unit can be booked: it is active and its campsite is published. */
    public boolean isBookable() {
        return active && campsite.isPublished();
    }
}
