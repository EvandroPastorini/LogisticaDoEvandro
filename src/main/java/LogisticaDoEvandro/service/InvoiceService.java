package LogisticaDoEvandro.service;

import LogisticaDoEvandro.dto.common.PageResponse;
import LogisticaDoEvandro.dto.invoice.CreateInvoiceRequest;
import LogisticaDoEvandro.dto.invoice.InvoiceResponse;
import LogisticaDoEvandro.dto.invoice.UpdateInvoiceRequest;
import LogisticaDoEvandro.entity.Invoice;
import LogisticaDoEvandro.entity.InvoiceStatus;
import LogisticaDoEvandro.exception.BadRequestException;
import LogisticaDoEvandro.exception.BusinessException;
import LogisticaDoEvandro.exception.ConflictException;
import LogisticaDoEvandro.exception.NotFoundException;
import LogisticaDoEvandro.repository.InvoiceRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "number", "customerName", "amount", "dueDate", "status", "createdAt", "updatedAt"
    );

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceResponse> listInvoices(
            InvoiceStatus status,
            String customerName,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("INVALID_SORT_FIELD", "Invalid sortBy value");
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("INVALID_SORT_DIRECTION", "Direction must be asc or desc");
        }

        Sort sort = Sort.by(sortDirection, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Invoice> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (customerName != null && !customerName.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("customerName")),
                        "%" + customerName.toLowerCase() + "%"
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<InvoiceResponse> result = invoiceRepository.findAll(specification, pageable)
                .map(this::toResponse);

        return new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getById(Long id) {
        return toResponse(findInvoice(id));
    }

    @Transactional
    public InvoiceResponse create(CreateInvoiceRequest request) {
        if (invoiceRepository.existsByNumber(request.number())) {
            throw new ConflictException("INVOICE_NUMBER_ALREADY_EXISTS", "Invoice number already exists");
        }

        Invoice invoice = new Invoice();
        invoice.setNumber(request.number());
        invoice.setCustomerName(request.customerName());
        invoice.setDescription(request.description());
        invoice.setAmount(request.amount());
        invoice.setDueDate(request.dueDate());
        invoice.setStatus(InvoiceStatus.PENDING);

        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceResponse update(Long id, UpdateInvoiceRequest request) {
        Invoice invoice = findInvoice(id);

        if (invoice.getStatus() == InvoiceStatus.CANCELED) {
            throw new BusinessException("CANCELED_INVOICE_IMMUTABLE", "Canceled invoices cannot be updated");
        }

        invoiceRepository.findByNumber(request.number())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("INVOICE_NUMBER_ALREADY_EXISTS", "Invoice number already exists");
                });

        invoice.setNumber(request.number());
        invoice.setCustomerName(request.customerName());
        invoice.setDescription(request.description());
        invoice.setAmount(request.amount());
        invoice.setDueDate(request.dueDate());

        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceResponse updateStatus(Long id, InvoiceStatus newStatus) {
        Invoice invoice = findInvoice(id);
        validateStatusTransition(invoice.getStatus(), newStatus);
        invoice.setStatus(newStatus);
        return toResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public void delete(Long id) {
        Invoice invoice = findInvoice(id);
        invoiceRepository.delete(invoice);
    }

    private void validateStatusTransition(InvoiceStatus currentStatus, InvoiceStatus newStatus) {
        if (currentStatus == InvoiceStatus.PAID && newStatus == InvoiceStatus.PENDING) {
            throw new BusinessException("INVALID_STATUS_TRANSITION", "Paid invoice cannot return to PENDING");
        }

        if (currentStatus == InvoiceStatus.CANCELED && newStatus == InvoiceStatus.PAID) {
            throw new BusinessException("INVALID_STATUS_TRANSITION", "Canceled invoice cannot change to PAID");
        }
    }

    private Invoice findInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("INVOICE_NOT_FOUND", "Invoice not found"));
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getNumber(),
                invoice.getCustomerName(),
                invoice.getDescription(),
                invoice.getAmount(),
                invoice.getDueDate(),
                invoice.getStatus(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }
}
