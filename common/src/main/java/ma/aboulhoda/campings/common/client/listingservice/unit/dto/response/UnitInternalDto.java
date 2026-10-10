package ma.aboulhoda.campings.common.client.listingservice.unit.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UnitInternalDto {
    private String id;
    private String name;
    private String campsiteId;
    private String campsiteName;
    private String hostId;
    private int capacity;
    private BigDecimal nightlyPrice;
    /** True when the unit is active and its campsite is published. */
    private boolean bookable;
}
