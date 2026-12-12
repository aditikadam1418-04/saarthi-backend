
package saarthi_backend.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${saarthi.counsellor.email:aditikadam486@gmail.com}")
    private String counsellorEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBookingRequest(
            String counsellorName,
            String studentName,
            String studentEmail,
            String date,
            String time,
            String zoomLink,
            String confirmUrl,
            String rejectUrl) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(counsellorEmail);
        message.setSubject(
            "Saarthi - New Counselling Booking Request"
        );

        message.setText(
            "Hello " + counsellorName + ",\n\n" +
            "You have received a new counselling booking request.\n\n" +
            "Student Name: " + studentName + "\n" +
            "Student Email: " + studentEmail + "\n" +
            "Selected Date: " + date + "\n" +
            "Selected Time: " + time + "\n" +
            "Zoom Meeting Link: " +
            (zoomLink == null || zoomLink.isBlank()
                ? "Meeting link will be shared after confirmation."
                : zoomLink) +
            "\n\nCONFIRM BOOKING:\n" + confirmUrl +
            "\n\nREJECT BOOKING:\n" + rejectUrl +
            "\n\nPlease select the appropriate link to respond.\n\n" +
            "Regards,\nSaarthi Team"
        );

        mailSender.send(message);
    }
}
