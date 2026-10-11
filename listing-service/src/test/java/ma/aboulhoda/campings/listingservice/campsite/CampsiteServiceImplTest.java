package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.listingservice.campsite.util.CampsiteStatus;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampsiteServiceImplTest {

    @Mock
    private CampsiteRepo repo;
    @Mock
    private ReservationClientService reservationClient;
    @InjectMocks
    private CampsiteServiceImpl campsiteService;

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private static void loginAs(String userId) {
        UserContextHolder.setUserInfo(new UserInfo(userId, userId + "@example.com", Set.of("ROLE_HOST")));
    }

    private static Campsite campsite(CampsiteStatus status) {
        return Campsite.builder().id("c-1").hostId("host-1").name("Oasis Camp").region(Region.DRAA_TAFILALET)
                .city("Merzouga").status(status).units(new ArrayList<>()).build();
    }

    private static Unit unit(Campsite campsite, String id, int capacity, String price, boolean active) {
        Unit unit = Unit.builder().id(id).campsite(campsite).name(id).type(UnitType.GLAMPING_TENT)
                .capacity(capacity).nightlyPrice(new BigDecimal(price)).active(active).build();
        campsite.getUnits().add(unit);
        return unit;
    }

    @Test
    void createStartsAsADraftOwnedByTheCaller() {
        loginAs("host-1");
        when(repo.save(any(Campsite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Campsite created = campsiteService.create(Campsite.builder().hostId("someone-else").status(CampsiteStatus.PUBLISHED).build());

        assertThat(created.getHostId()).isEqualTo("host-1");
        assertThat(created.getStatus()).isEqualTo(CampsiteStatus.DRAFT);
    }

    @Test
    void onlyTheHostCanManageACampsite() {
        loginAs("host-2");
        when(repo.findById("c-1")).thenReturn(Optional.of(campsite(CampsiteStatus.DRAFT)));

        assertThatThrownBy(() -> campsiteService.publish("c-1")).isInstanceOf(ForbiddenRequestException.class);
    }

    @Test
    void publishingNeedsAnActiveUnit() {
        loginAs("host-1");
        Campsite campsite = campsite(CampsiteStatus.DRAFT);
        unit(campsite, "u-1", 2, "300.00", false);
        when(repo.findById("c-1")).thenReturn(Optional.of(campsite));

        assertThatThrownBy(() -> campsiteService.publish("c-1")).isInstanceOf(InvalidArgumentsException.class);
    }

    @Test
    void publishMakesTheCampsiteVisible() {
        loginAs("host-1");
        Campsite campsite = campsite(CampsiteStatus.DRAFT);
        unit(campsite, "u-1", 2, "300.00", true);
        when(repo.findById("c-1")).thenReturn(Optional.of(campsite));
        when(repo.save(campsite)).thenReturn(campsite);

        assertThat(campsiteService.publish("c-1").getStatus()).isEqualTo(CampsiteStatus.PUBLISHED);
    }

    @Test
    void draftsAreHiddenFromOtherUsers() {
        when(repo.findById("c-1")).thenReturn(Optional.of(campsite(CampsiteStatus.DRAFT)));

        assertThatThrownBy(() -> campsiteService.findVisibleById("c-1")).isInstanceOf(ResourceNotFoundException.class);

        loginAs("host-1");
        assertThat(campsiteService.findVisibleById("c-1").getId()).isEqualTo("c-1");
    }

    @Test
    void availabilityMarksBookedUnitsAndSkipsUnitsThatAreTooSmallOrInactive() {
        Campsite campsite = campsite(CampsiteStatus.PUBLISHED);
        Unit tent = unit(campsite, "u-tent", 4, "250.00", true);
        Unit bungalow = unit(campsite, "u-bungalow", 6, "600.00", true);
        unit(campsite, "u-small", 2, "150.00", true);
        unit(campsite, "u-closed", 6, "100.00", false);
        LocalDate checkIn = LocalDate.now().plusDays(10);
        LocalDate checkOut = checkIn.plusDays(3);
        when(repo.findById("c-1")).thenReturn(Optional.of(campsite));
        when(reservationClient.findBookedUnitIds(List.of("u-tent", "u-bungalow"), checkIn, checkOut))
                .thenReturn(Set.of("u-bungalow"));

        Map<Unit, Boolean> availability = campsiteService.availability("c-1", checkIn, checkOut, 4);

        assertThat(availability).containsExactly(Map.entry(tent, true), Map.entry(bungalow, false));
    }

    @Test
    void availabilityRejectsAnEmptyStay() {
        LocalDate day = LocalDate.now().plusDays(5);

        assertThatThrownBy(() -> campsiteService.availability("c-1", day, day, null))
                .isInstanceOf(InvalidArgumentsException.class);
        verifyNoInteractions(reservationClient);
    }
}
