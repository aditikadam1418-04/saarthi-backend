
package saarthi_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import saarthi_backend.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByConfirmationToken(String confirmationToken);
}
