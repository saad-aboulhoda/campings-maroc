package ma.aboulhoda.campings.common.client.listingservice.unit;

import ma.aboulhoda.campings.common.client.listingservice.ListingServiceClient;
import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.common.system.exception.ServiceUnavailableException;
import ma.aboulhoda.campings.common.system.util.StatusCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UnitClientService {
    private final ListingServiceClient listingClient;

    public UnitInternalDto findById(String unitId) {
        Result<UnitInternalDto> result = listingClient.findUnitById(unitId);
        if (result.getCode() == StatusCode.SERVICE_UNAVAILABLE) {
            throw new ServiceUnavailableException("The listing service is unavailable, please try again later.");
        }
        if (result.getData() == null) {
            throw new ResourceNotFoundException("The unit was not found.");
        }
        return result.getData();
    }
}
