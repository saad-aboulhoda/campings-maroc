package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.CampsiteStatus;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Campsite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    private String hostId;
    private String name;
    @Column(length = 2000)
    private String description;
    @Enumerated(EnumType.STRING)
    private Region region;
    private String city;
    private String address;
    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;
    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private CampsiteStatus status = CampsiteStatus.DRAFT;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "campsite_amenities", joinColumns = @JoinColumn(name = "campsite_id"))
    @Column(name = "amenity")
    @Enumerated(EnumType.STRING)
    private Set<Amenity> amenities = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "campsite")
    private List<Unit> units = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isOwnedBy(String userId) {
        return hostId.equals(userId);
    }

    public boolean isPublished() {
        return status == CampsiteStatus.PUBLISHED;
    }
}
