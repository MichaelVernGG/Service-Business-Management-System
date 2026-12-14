package com.michael.sbms.service;

import com.michael.sbms.model.Customer;
import com.michael.sbms.model.JobOrder;
import com.michael.sbms.repository.CustomerRepository;
import com.michael.sbms.repository.JobOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class JobOrderService {

    private final JobOrderRepository jobOrderRepository;
    private final CustomerRepository customerRepository;

    public JobOrderService(
            JobOrderRepository jobOrderRepository,
            CustomerRepository customerRepository) {
        this.jobOrderRepository = jobOrderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<JobOrder> getAll() {
        return jobOrderRepository.findAll();
    }

    public JobOrder save(JobOrder jobOrder) {
        if (jobOrder.getCustomer() == null || jobOrder.getCustomer().getId() == null) {
            throw new IllegalArgumentException("A customer must be selected for the job order.");
        }

        Long customerId = jobOrder.getCustomer().getId();
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + customerId));

        jobOrder.setCustomer(customer);
        if (jobOrder.getDate() == null) {
            jobOrder.setDate(LocalDate.now());
        }

        return jobOrderRepository.save(jobOrder);
    }

    @Transactional(readOnly = true)
    public JobOrder getById(Long id) {
        return jobOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Job order not found: " + id));
    }

    public void delete(Long id) {
        if (!jobOrderRepository.existsById(id)) {
            throw new EntityNotFoundException("Job order not found: " + id);
        }
        jobOrderRepository.deleteById(id);
    }
}
