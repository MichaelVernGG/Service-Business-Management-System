package com.michael.sbms.controller.api;

import com.michael.sbms.model.Customer;
import com.michael.sbms.model.JobOrder;
import com.michael.sbms.service.JobOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobOrderApiController {
    private final JobOrderService service;
    public JobOrderApiController(JobOrderService service) { this.service = service; }

    @GetMapping
    public List<JobResponse> list() { return service.getAll().stream().map(JobResponse::from).toList(); }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable Long id) { return JobResponse.from(service.getById(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request) {
        return JobResponse.from(service.save(request.toEntity()));
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        JobOrder job = service.getById(id);
        request.apply(job);
        return JobResponse.from(service.save(job));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    public record JobRequest(@NotNull Long customerId, @NotBlank @Size(max=255) String serviceType,
            @Size(max=2000) String description, @NotNull JobOrder.Status status,
            @NotNull @PositiveOrZero Double amount, @NotNull JobOrder.PaymentStatus paymentStatus,
            LocalDate date) {
        JobOrder toEntity() { JobOrder j = new JobOrder(); apply(j); return j; }
        void apply(JobOrder j) {
            Customer c = new Customer(); c.setId(customerId); j.setCustomer(c);
            j.setServiceType(serviceType.trim()); j.setDescription(description);
            j.setStatus(status); j.setAmount(amount); j.setPaymentStatus(paymentStatus); j.setDate(date);
        }
    }

    public record JobResponse(Long id, Long customerId, String customerName, String serviceType,
            String description, JobOrder.Status status, Double amount,
            JobOrder.PaymentStatus paymentStatus, LocalDate date) {
        static JobResponse from(JobOrder j) {
            return new JobResponse(j.getId(), j.getCustomer().getId(), j.getCustomer().getName(),
                    j.getServiceType(), j.getDescription(), j.getStatus(), j.getAmount(),
                    j.getPaymentStatus(), j.getDate());
        }
    }
}
