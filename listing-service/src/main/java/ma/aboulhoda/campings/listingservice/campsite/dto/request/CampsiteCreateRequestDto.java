package ma.aboulhoda.campings.listingservice.campsite.dto.request;

import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Data
public class CampsiteCreateRequestDto {
    @NotBlank(message = "The campsite name is required")
    @Size(max = 150, message = "The name cannot be more than 150 characters")
    private String name;
    @Size(max = 2000, message = "The description cannot be more than 2000 characters")
    private String description;
    @NotNull(message = "The region is required")
    private Region region;
    @NotBlank(message = "The city is required")
    @Size(max = 100, message = "The city cannot be more than 100 characters")
    private String city;
    @Size(max = 255, message = "The address cannot be more than 255 characters")
    private String address;
    @DecimalMin(value = "20.0", message = "The latitude must be inside Morocco")
    @DecimalMax(value = "36.5", message = "The latitude must be inside Morocco")
    private BigDecimal latitude;
    @DecimalMin(value = "-17.5", message = "The longitude must be inside Morocco")
    @DecimalMax(value = "-0.5", message = "The longitude must be inside Morocco")
    private BigDecimal longitude;
    private Set<Amenity> amenities = new HashSet<>();
}
