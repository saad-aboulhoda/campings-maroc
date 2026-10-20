package ma.aboulhoda.campings.messagingservice.conversation;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationServiceImplTest {

    @Mock
    private ConversationRepo repo;
    @Mock
    private ReservationClientService reservationClient;
    @InjectMocks
    private ConversationServiceImpl conversationService;

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private static void loginAs(String userId) {
        UserContextHolder.setUserInfo(new UserInfo(userId, userId + "@example.com", Set.of("ROLE_CAMPER")));
    }

    private static ReservationInternalDto reservation() {
        ReservationInternalDto reservation = new ReservationInternalDto();
        reservation.setId("r-1");
        reservation.setCamperId("camper-1");
        reservation.setHostId("host-1");
        return reservation;
    }

    @Test
    void theHostCanOpenTheConversationOfAReservation() {
        loginAs("host-1");
        when(repo.findByReservationId("r-1")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation());
        when(repo.saveAndFlush(any(Conversation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Conversation conversation = conversationService.openForReservation("r-1");

        assertThat(conversation.getCamperId()).isEqualTo("camper-1");
        assertThat(conversation.getHostId()).isEqualTo("host-1");
    }

    @Test
    void anExistingConversationIsReused() {
        loginAs("camper-1");
        Conversation existing = Conversation.builder().id("conv-1").reservationId("r-1").camperId("camper-1").hostId("host-1").build();
        when(repo.findByReservationId("r-1")).thenReturn(Optional.of(existing));

        assertThat(conversationService.openForReservation("r-1")).isSameAs(existing);
        verifyNoInteractions(reservationClient);
    }

    @Test
    void outsidersCannotOpenAConversation() {
        loginAs("stranger");
        when(repo.findByReservationId("r-1")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation());

        assertThatThrownBy(() -> conversationService.openForReservation("r-1")).isInstanceOf(ForbiddenRequestException.class);
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void outsidersCannotReadAConversation() {
        loginAs("stranger");
        Conversation existing = Conversation.builder().id("conv-1").reservationId("r-1").camperId("camper-1").hostId("host-1").build();
        when(repo.findById("conv-1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> conversationService.findForParticipant("conv-1")).isInstanceOf(ResourceNotFoundException.class);
    }
}
