package services;

import domain.CartItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import persistance.dao.booking.BookingDAO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingDAO bookingDAO;

    private BookingService service() {
        return new BookingService(bookingDAO);
    }

    @Test
    void checkoutRejectsEmptyCartOrMissingUser() {
        List<CartItem> cart = new ArrayList<>();
        assertFalse(service().checkout("anna", cart));
        assertFalse(service().checkout("", List.of(new CartItem(1, 1, LocalDate.now()))));
        assertFalse(service().checkout(null, List.of(new CartItem(1, 1, LocalDate.now()))));
        verify(bookingDAO, never()).addBookings(anyString(), anyList());
    }

    @Test
    void checkoutDelegatesAndClearsCart() {
        List<CartItem> cart = new ArrayList<>();
        cart.add(new CartItem(1, 2, LocalDate.now()));
        cart.add(new CartItem(2, 1, LocalDate.now().plusDays(3)));

        assertTrue(service().checkout("anna", cart));

        verify(bookingDAO).addBookings(anyString(), anyList());
        assertTrue(cart.isEmpty(), "cart should be cleared after successful checkout");
    }

    @Test
    void deleteRejectsInvalidIds() {
        assertFalse(service().delete(0));
        assertFalse(service().delete(-5));
        verify(bookingDAO, never()).delete(any(Long.class));

        assertTrue(service().delete(7));
        verify(bookingDAO).delete(7L);
    }

    @Test
    void getByUsernameReturnsEmptyListForBlankUser() {
        assertTrue(service().getByUsername(" ").isEmpty());
        assertTrue(service().getByUsername(null).isEmpty());
        verify(bookingDAO, never()).getByUsername(anyString());
    }
}
