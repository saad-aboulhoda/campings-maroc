package ma.aboulhoda.campings.messagingservice.message;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.messagingservice.conversation.Conversation;
import ma.aboulhoda.campings.messagingservice.conversation.ConversationRepo;
import ma.aboulhoda.campings.messagingservice.conversation.ConversationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepo repo;
    @Mock
    private ConversationService conversationService;
    @Mock
    private ConversationRepo conversationRepo;
    @InjectMocks
    private MessageServiceImpl messageService;

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    @Test
    void sendStoresTheTrimmedMessageAndBumpsTheConversation() {
        UserContextHolder.setUserInfo(new UserInfo("camper-1", "camper@example.com", Set.of("ROLE_CAMPER")));
        Conversation conversation = Conversation.builder().id("conv-1").camperId("camper-1").hostId("host-1").build();
        when(conversationService.findForParticipant("conv-1")).thenReturn(conversation);
        when(repo.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Message message = messageService.send("conv-1", "  Is there shade near the pitch?  ");

        assertThat(message.getContent()).isEqualTo("Is there shade near the pitch?");
        assertThat(message.getSenderId()).isEqualTo("camper-1");
        assertThat(conversation.getLastMessageAt()).isNotNull();
        verify(conversationRepo).save(conversation);
    }

    @Test
    void outsidersCannotPost() {
        UserContextHolder.setUserInfo(new UserInfo("stranger", "stranger@example.com", Set.of("ROLE_CAMPER")));
        when(conversationService.findForParticipant("conv-1")).thenThrow(new ResourceNotFoundException("The conversation was not found."));

        assertThatThrownBy(() -> messageService.send("conv-1", "hello")).isInstanceOf(ResourceNotFoundException.class);
        verify(repo, never()).save(any());
    }
}
