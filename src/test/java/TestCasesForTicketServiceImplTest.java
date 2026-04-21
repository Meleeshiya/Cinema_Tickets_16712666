import org.junit.Before;
import org.junit.Test;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.TicketServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class TestCasesForTicketServiceImplTest {

    private TicketPaymentService paymentService;
    private SeatReservationService reservationService;
    private TicketServiceImpl ticketService;

    @Before
    public void setUp() {
        paymentService = mock(TicketPaymentService.class);
        reservationService = mock(SeatReservationService.class);
        ticketService = new TicketServiceImpl(paymentService, reservationService);
    }

    @Test
    public void shouldProcessValidPurchase() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest childTicket = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);

        long accountId = 123456789L;
        ticketService.purchaseTickets(accountId, adultTicket, childTicket);

        verify(paymentService).makePayment(123456789L, (2 * 25) + (1 * 15));
        verify(reservationService).reserveSeat(123456789L, 3);
    }

    @Test
    public void shouldRejectChildTicketsPurchaseWithoutAdult() {
        TicketTypeRequest childTicket = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);

        try{
            ticketService.purchaseTickets(1L, childTicket);
            fail("Expected InvalidPurchaseException to be thrown");
        } catch (InvalidPurchaseException e) {
            System.out.println("Error : Child tickets cannot be purchased without purchasing an Adult ticket.");
        }
    }

    @Test
    public void shouldRejectInfantTicketsPurchaseWithoutAdult() {
        TicketTypeRequest infantTicket = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        try{
            ticketService.purchaseTickets(1L, infantTicket);
            fail("Expected InvalidPurchaseException to be thrown");
        } catch (InvalidPurchaseException e) {
            System.out.println("Error : Infant tickets cannot be purchased without purchasing an Adult ticket.");
        }
    }

    @Test
    public void shouldRejectMoreThan25Tickets() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);

        try{
            ticketService.purchaseTickets(1L, adultTicket);
            fail("Expected InvalidPurchaseException to be thrown");
        } catch (InvalidPurchaseException e) {
            System.out.println("Error : Only a maximum of 25 tickets that can be purchased at a time.");
        }
    }

    @Test
    public void shouldRejectPurchaseForInvalidAccountId() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        try{
            ticketService.purchaseTickets(0L, adultTicket);
            fail("Expected InvalidPurchaseException to be thrown");
        } catch (InvalidPurchaseException e) {
            System.out.println("Error : Account Id invalid. ");
        }

    }

    @Test
    public void shouldRejectPurchaseForInvalidAccountId2() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        try{
            ticketService.purchaseTickets(-1L, adultTicket);
            fail("Expected InvalidPurchaseException to be thrown");
        } catch (InvalidPurchaseException e) {
            System.out.println("Error : Account Id invalid." );
        }

    }

    @Test
    public void shouldNotReserveSeatForInfant() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest infantTicket = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        ticketService.purchaseTickets(1L, adultTicket, infantTicket);

        verify(paymentService).makePayment(1L, 50); // Only two adult tickets should be charged
        verify(reservationService).reserveSeat(1L, 2); // Only Two seats should be allocated
    }
}
