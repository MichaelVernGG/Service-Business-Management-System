package com.michael.sbms.controller.api;

import com.michael.sbms.model.Customer;
import com.michael.sbms.service.CustomerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {
    private final CustomerService service;
    public CustomerApiController(CustomerService service) { this.service = service; }

    @GetMapping
    public List<CustomerResponse> list(@RequestParam(required = false) String search) {
        List<Customer> items = search == null || search.isBlank()
                ? service.getAll() : service.searchByName(search);
        return items.stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return CustomerResponse.from(service.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        return CustomerResponse.from(service.save(request.toEntity()));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        Customer customer = service.getById(id);
        request.apply(customer);
        return CustomerResponse.from(service.save(customer));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }

    public record CustomerRequest(@NotBlank @Size(max=255) String name,
            @NotBlank @Size(max=100) String contactNumber,
            @Size(max=255) String address, @Size(max=1000) String notes) {
        Customer toEntity() { Customer c = new Customer(); apply(c); return c; }
        void apply(Customer c) {
            c.setName(name.trim()); c.setContactNumber(contactNumber.trim());
            c.setAddress(address); c.setNotes(notes);
        }
    }

    public record CustomerResponse(Long id, String name, String contactNumber, String address, String notes) {
        static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.getId(), c.getName(), c.getContactNumber(), c.getAddress(), c.getNotes());
        }
    }
}
