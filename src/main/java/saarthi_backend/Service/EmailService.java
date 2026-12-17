package saarthi_backend.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Value("${RESEND_API_KEY}")
    private String resendApiKey;

    @Value("${saarthi.counsellor.email:aditikadam486@gmail.com}")
    private String counsellorEmail;

    public void sendBookingRequest(
            String counsellorName,
            String studentName,
            String studentEmail,
            String date,
            String time,
            String zoomLink,
            String confirmUrl,
            String rejectUrl) {

        String emailText =
                "Hello " + counsellorName + ",\n\n" +

                "You have received a new counselling booking request.\n\n" +

                "Student Name: " + studentName + "\n" +
                "Student Email: " + studentEmail + "\n" +
                "Selected Date: " + date + "\n" +
                "Selected Time: " + time + "\n\n" +

                "Zoom Meeting Link: " +
                (zoomLink == null || zoomLink.isBlank()
                        ? "Meeting link will be shared after confirmation."
                        : zoomLink) +

                "\n\nCONFIRM BOOKING:\n" +
                confirmUrl +

                "\n\nREJECT BOOKING:\n" +
                rejectUrl +

                "\n\nPlease select the appropriate link to respond." +
                "\n\nRegards,\nSaarthi Team";

        String json = "{"
                + "\"from\":\"Saarthi <onboarding@resend.dev>\","
                + "\"to\":[\"aditikadam1418@gmail.com\"],"
                + "\"subject\":\"Saarthi - New Counselling Booking Request\","
                + "\"text\":\"" + escapeJson(emailText) + "\""
                + "}";

        try {

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.resend.com/emails"))
                    .header("Authorization", "Bearer " + resendApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            System.out.println(
                    "Resend response status: "
                            + response.statusCode()
            );

            System.out.println(
                    "Resend response: "
                            + response.body()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {

                throw new RuntimeException(
                        "Resend email failed: "
                                + response.body()
                );
            }

            System.out.println(
                    "RESEND EMAIL SENT SUCCESSFULLY."
            );

        } catch (Exception e) {

            System.err.println(
                    "========== RESEND EMAIL ERROR =========="
            );

            System.err.println(
                    e.getMessage()
            );

            System.err.println(
                    "========================================"
            );

            throw new RuntimeException(
                    "Resend email failed.",
                    e
            );
        }
    }

    private String escapeJson(String text) {

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}