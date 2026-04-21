package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

public class TicketServiceImpl implements TicketService {
    private static final int MAX_TICKETS = 25;
    private static final int ADULT_TICKET_PRICE = 25;
    private static final int CHILD_TICKET_PRICE = 15;

    private final TicketPaymentService paymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService paymentService, SeatReservationService seatReservationService) {
        this.paymentService = paymentService;
        this.seatReservationService = seatReservationService;
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {
        validateCustomerRequest(accountId, ticketTypeRequests);

        int totalTicketCost = calculateTotalAmount(ticketTypeRequests);
        int seatsToReserve = calculateSeatsToReserve(ticketTypeRequests);

        processPayment(accountId, totalTicketCost);
        reserveSeats(accountId, seatsToReserve);

    }

    private void validateCustomerRequest(Long accountId, TicketTypeRequest[] ticketTypeRequests) {
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException();
        }

        int totalTickets = 0;
        int adultTickets = 0;
        int childTickets = 0;
        int infantTickets = 0;

        for (TicketTypeRequest request : ticketTypeRequests) {
            switch (request.getTicketType()) {
                case ADULT:
                    adultTickets += request.getNoOfTickets();
                    break;
                case CHILD:
                    childTickets += request.getNoOfTickets();
                    break;
                case INFANT:
                    infantTickets += request.getNoOfTickets();
                    break;
            }
            totalTickets += request.getNoOfTickets();
        }

        if (totalTickets > MAX_TICKETS) {
            throw new InvalidPurchaseException();
        }

        if ((childTickets > 0 || infantTickets > 0) && adultTickets == 0) {
            throw new InvalidPurchaseException();
        }

    }

    private int calculateTotalAmount(TicketTypeRequest... ticketTypeRequests) {
        int totalAmount = 0;
        for (TicketTypeRequest request : ticketTypeRequests) {
            if (request.getTicketType() == TicketTypeRequest.Type.ADULT) {
                totalAmount += request.getNoOfTickets() * ADULT_TICKET_PRICE;
            } else if (request.getTicketType() == TicketTypeRequest.Type.CHILD) {
                totalAmount += request.getNoOfTickets() * CHILD_TICKET_PRICE;
            }
        }
        return totalAmount;
    }

    private int calculateSeatsToReserve(TicketTypeRequest... ticketTypeRequests) {
        int seatsToReserve = 0;
        for (TicketTypeRequest request : ticketTypeRequests) {
            if (request.getTicketType() != TicketTypeRequest.Type.INFANT) {
                seatsToReserve += request.getNoOfTickets();
            }
        }
        return seatsToReserve;
    }

    private void processPayment(Long accountId, int totalTicketCost) {
        paymentService.makePayment(accountId, totalTicketCost);
    }

    private void reserveSeats(Long accountId, int seatsToReserve) {
        seatReservationService.reserveSeat(accountId, seatsToReserve);
    }

}

