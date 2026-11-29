package backend.JalsahApplication.Reposotiry;

import backend.JalsahApplication.Dto.Response.RefundReason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundReasonRepository extends JpaRepository<RefundReason, String> {

    List<RefundReason> findAllByOrderByCreatedAtAsc();
}