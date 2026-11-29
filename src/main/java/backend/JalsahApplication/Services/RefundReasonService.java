package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.RefundReasonResponse;
import backend.JalsahApplication.Dto.Response.RefundReason;
import backend.JalsahApplication.Reposotiry.RefundReasonRepository;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RefundReasonService {

    private final RefundReasonRepository repository;

    @Transactional(readOnly = true)
    public List<RefundReasonResponse> list() {
        return repository.findAllByOrderByCreatedAtAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public RefundReasonResponse create(String text) {
        return toResponse(repository.save(RefundReason.builder().reasonText(text.trim()).build()));
    }

    @Transactional
    public RefundReasonResponse update(String id, String text) {
        RefundReason reason = repository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        reason.setReasonText(text.trim());
        return toResponse(repository.save(reason));
    }

    @Transactional
    public void delete(String id) {
        RefundReason reason = repository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        repository.delete(reason);
    }

    private RefundReasonResponse toResponse(RefundReason r) {
        return new RefundReasonResponse(r.getId(), r.getReasonText(), r.getCreatedAt());
    }
}
