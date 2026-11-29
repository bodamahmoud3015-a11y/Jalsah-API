package backend.JalsahApplication.Dto.Response;

import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "refund_reasons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RefundReason extends BaseEntity {

    @Column(name = "reason_text", nullable = false, length = 300)
    private String reasonText;
}
