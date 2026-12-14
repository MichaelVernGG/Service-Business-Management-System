package com.michael.sbms.service;

import com.michael.sbms.model.Customer;
import com.michael.sbms.model.JobOrder;
import com.michael.sbms.repository.CustomerRepository;
import com.michael.sbms.repository.JobOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobOrderServiceTest {

    @Mock
    private JobOrderRepository jobOrderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void saveLoadsCustomerAndSetsDefaultDate() {
        JobOrderService service = new JobOrderService(jobOrderRepository, customerRepository);
        Customer customer = new Customer();
        customer.setId(12L);

        JobOrder jobOrder = new JobOrder();
        Customer submittedCustomer = new Customer();
        submittedCustomer.setId(12L);
        jobOrder.setCustomer(submittedCustomer);

        when(customerRepository.findById(12L)).thenReturn(Optional.of(customer));
        when(jobOrderRepository.save(any(JobOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JobOrder saved = service.save(jobOrder);

        assertSame(customer, saved.getCustomer());
        assertEquals(LocalDate.now(), saved.getDate());
        verify(jobOrderRepository).save(jobOrder);
    }

    @Test
    void saveRejectsMissingCustomerSelection() {
        JobOrderService service = new JobOrderService(jobOrderRepository, customerRepository);

        assertThrows(IllegalArgumentException.class, () -> service.save(new JobOrder()));

        verifyNoInteractions(customerRepository, jobOrderRepository);
    }

    @Test
    void saveRejectsUnknownCustomer() {
        JobOrderService service = new JobOrderService(jobOrderRepository, customerRepository);
        Customer submittedCustomer = new Customer();
        submittedCustomer.setId(404L);
        JobOrder jobOrder = new JobOrder();
        jobOrder.setCustomer(submittedCustomer);
        when(customerRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.save(jobOrder));

        verify(jobOrderRepository, never()).save(any(JobOrder.class));
    }
}
