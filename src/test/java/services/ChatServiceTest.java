package services;

import domain.Message;
import domain.User;
import domain.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import persistance.dao.conversation.ConversationDAO;
import persistance.dao.message.MessageDAO;
import persistance.dao.user.UserDAO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock private ConversationDAO conversationDAO;
    @Mock private MessageDAO messageDAO;
    @Mock private UserDAO userDAO;

    private ChatService service() {
        return new ChatService(conversationDAO, messageDAO, userDAO);
    }

    @Test
    void startConversationRejectsSelfAndUnknownUsers() {
        assertThrows(IllegalArgumentException.class, () -> service().startConversation("anna", "anna"));
        assertThrows(IllegalArgumentException.class, () -> service().startConversation("anna", " "));

        when(userDAO.getByUsername("ghost")).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> service().startConversation("anna", "ghost"));

        verify(conversationDAO, never()).createConversation(anyString(), anyString());
    }

    @Test
    void startConversationDelegatesForExistingUser() {
        when(userDAO.getByUsername("bob"))
                .thenReturn(new User("bob", "x", UserRole.CUSTOMER, "b@s.it", "Italy"));

        service().startConversation("anna", "bob");
        verify(conversationDAO).createConversation("anna", "bob");
    }

    @Test
    void sendMessageBuildsOutgoingMessage() {
        service().sendMessage(3, "anna", "ciao!");

        ArgumentCaptor<Message> saved = ArgumentCaptor.forClass(Message.class);
        verify(messageDAO).save(saved.capture());
        assertEquals(3, saved.getValue().getConversationId());
        assertEquals("anna", saved.getValue().getSenderId());
        assertEquals("ciao!", saved.getValue().getContent());
    }
}
