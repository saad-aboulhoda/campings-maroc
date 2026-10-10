package ma.aboulhoda.campings.listingservice.unit.dto.response;

import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UnitDto {
    private String id;
    private String campsiteId;
    private String name;
    private UnitType type;
    private int capacity;
    private BigDecimal nightlyPrice;
    private boolean active;
    /** Only set by the availability endpoint. */
    private Boolean available;
}
