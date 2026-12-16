package saarthi_backend.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import saarthi_backend.Service.EmailService;
import saarthi_backend.entity.Booking;
import saarthi_backend.repository.BookingRepository;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public BookingController(
            BookingRepository bookingRepository,
            EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody Map<String, String> data) {

        System.out.println("========== BOOKING REQUEST RECEIVED ==========");

        String counsellorName = data.get("counsellorName");
        String date = data.get("date");
        String time = data.get("time");

        System.out.println("Counsellor: " + counsellorName);
        System.out.println("Date: " + date);
        System.out.println("Time: " + time);

        if (counsellorName == null || counsellorName.isBlank()
                || date == null || date.isBlank()
                || time == null || time.isBlank()) {

            System.out.println("ERROR: Missing booking details.");

            return ResponseEntity.badRequest().body(
                Map.of(
                    "message",
                    "Counsellor, date and time are required."
                )
            );
        }

        System.out.println("Creating booking object...");

        Booking booking = new Booking(
            counsellorName.trim(),
            date.trim(),
            time.trim(),
            500.0,
            "Pending"
        );

        booking.setConfirmationToken(
            UUID.randomUUID().toString()
        );

        System.out.println("Saving booking to database...");

        Booking savedBooking = bookingRepository.save(booking);

        System.out.println(
            "BOOKING SAVED SUCCESSFULLY. ID = "
            + savedBooking.getId()
        );

        String baseUrl =
            "https://saarthi-backend-zcx0.onrender.com/api/bookings";

        try {

            System.out.println("Starting email sending...");

            emailService.sendBookingRequest(
                counsellorName.trim(),
                "Saarthi Student",
                "Not provided",
                date.trim(),
                time.trim(),
                "",

                baseUrl + "/" + savedBooking.getId()
                    + "/respond?token="
                    + savedBooking.getConfirmationToken()
                    + "&decision=confirm",

                baseUrl + "/" + savedBooking.getId()
                    + "/respond?token="
                    + savedBooking.getConfirmationToken()
                    + "&decision=reject"
            );

            System.out.println("EMAIL SENT SUCCESSFULLY.");

        } catch (Exception e) {

            System.err.println(
                "========== EMAIL SENDING ERROR =========="
            );

            System.err.println(
                "Error message: " + e.getMessage()
            );

            e.printStackTrace();

            System.err.println(
                "========================================="
            );

            return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR
            ).body(
                Map.of(
                    "message",
                    "Booking saved, but email could not be sent.",
                    "bookingId",
                    savedBooking.getId()
                )
            );
        }

        System.out.println(
            "========== BOOKING COMPLETED SUCCESSFULLY =========="
        );

        return ResponseEntity.status(
            HttpStatus.CREATED
        ).body(
            Map.of(
                "message",
                "Booking request sent. Waiting for confirmation.",
                "bookingId",
                savedBooking.getId(),
                "counsellorName",
                savedBooking.getCounsellorName(),
                "date",
                savedBooking.getDate(),
                "time",
                savedBooking.getTime(),
                "amount",
                savedBooking.getAmount(),
                "status",
                savedBooking.getStatus()
            )
        );
    }

    @GetMapping("/{id}/respond")
    public ResponseEntity<?> respondToBooking(
            @PathVariable Long id,
            @RequestParam String token,
            @RequestParam String decision) {

        Booking booking =
            bookingRepository.findById(id).orElse(null);

        if (booking == null
                || booking.getConfirmationToken() == null
                || !booking.getConfirmationToken().equals(token)) {

            return ResponseEntity.status(
                HttpStatus.NOT_FOUND
            ).body(
                "Invalid booking link."
            );
        }

        if (!"Pending".equalsIgnoreCase(
                booking.getStatus())) {

            return ResponseEntity.ok(
                "This booking has already been processed. Status: "
                    + booking.getStatus()
            );
        }

        if ("confirm".equalsIgnoreCase(decision)) {

            booking.setStatus("Confirmed");

        } else if ("reject".equalsIgnoreCase(decision)) {

            booking.setStatus("Rejected");

        } else {

            return ResponseEntity.badRequest()
                .body("Invalid decision.");
        }

        bookingRepository.save(booking);

        return ResponseEntity.ok(
            "Booking " + booking.getStatus()
                + ". You can close this page."
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(
            @PathVariable Long id) {

        return bookingRepository.findById(id)
            .<ResponseEntity<?>>map(
                booking ->
                    ResponseEntity.ok(
                        Map.of(
                            "bookingId",
                            booking.getId(),
                            "counsellorName",
                            booking.getCounsellorName(),
                            "date",
                            booking.getDate(),
                            "time",
                            booking.getTime(),
                            "amount",
                            booking.getAmount(),
                            "status",
                            booking.getStatus()
                        )
                    )
            )
            .orElseGet(
                () ->
                    ResponseEntity.status(
                        HttpStatus.NOT_FOUND
                    ).body(
                        Map.of(
                            "message",
                            "Booking not found."
                        )
                    )
            );
    }
}