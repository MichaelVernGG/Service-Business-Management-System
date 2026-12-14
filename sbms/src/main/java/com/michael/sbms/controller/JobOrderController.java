package com.michael.sbms.controller;

import com.michael.sbms.model.JobOrder;
import com.michael.sbms.service.CustomerService;
import com.michael.sbms.service.JobOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/jobs")
public class JobOrderController {

    private final JobOrderService jobOrderService;
    private final CustomerService customerService;

    public JobOrderController(
            JobOrderService jobOrderService,
            CustomerService customerService) {
        this.jobOrderService = jobOrderService;
        this.customerService = customerService;
    }

    @GetMapping
    public String listJobs(Model model) {
        model.addAttribute("jobs", jobOrderService.getAll());
        return "job-list";
    }

    @GetMapping("/new")
    public String newJob(Model model) {
        model.addAttribute("jobOrder", new JobOrder());
        model.addAttribute("customers", customerService.getAll());
        return "job-form";
    }

    @PostMapping("/save")
    public String saveJob(@ModelAttribute JobOrder jobOrder) {
        jobOrderService.save(jobOrder);
        return "redirect:/jobs";
    }

    @GetMapping("/edit/{id}")
    public String editJob(@PathVariable Long id, Model model) {
        model.addAttribute("jobOrder", jobOrderService.getById(id));
        model.addAttribute("customers", customerService.getAll());
        return "job-form";
    }

    @PostMapping("/delete/{id}")
    public String deleteJob(@PathVariable Long id) {
        jobOrderService.delete(id);
        return "redirect:/jobs";
    }
}
