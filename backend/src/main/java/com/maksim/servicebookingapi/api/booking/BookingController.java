package com.maksim.servicebookingapi.api.booking;

import com.maksim.servicebookingapi.api.booking.dto.BookingResponse;
import com.maksim.servicebookingapi.api.booking.dto.CreateBookingRequest;
import com.maksim.servicebookingapi.service.booking.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest req) {
        return bookingService.create(req);
    }

    @GetMapping("/providers/{providerId}/bookings")
    public List<BookingResponse> list(
            @PathVariable Long providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return bookingService.listForProviderAndDate(providerId, date);
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public BookingResponse cancel(@PathVariable Long bookingId) {
        return bookingService.cancel(bookingId);
    }
}
