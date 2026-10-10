package ma.aboulhoda.campings.listingservice.unit.dto.request;

import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UnitCreateRequestDto {
    @NotBlank(message = "The unit name is required")
    @Size(max = 100, message = "The unit name cannot be more than 100 characters")
    private String name;
    @NotNull(message = "The unit type is required")
    private UnitType type;
    @Min(value = 1, message = "The capacity must be at least 1")
    @Max(value = 20, message = "The capacity cannot be more than 20")
    private int capacity;
    @NotNull(message = "The nightly price is required")
    @DecimalMin(value = "1.00", message = "The nightly price must be at least 1.00 MAD")
    @DecimalMax(value = "100000.00", message = "The nightly price is too high")
    @Digits(integer = 8, fraction = 2, message = "The nightly price can have at most 2 decimals")
    private BigDecimal nightlyPrice;
}
