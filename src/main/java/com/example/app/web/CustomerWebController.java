package com.example.app.web;

import com.example.app.entity.Customer;
import com.example.app.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerWebController {

    private final CustomerService customerService;

    public CustomerWebController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String listCustomers(Model model) {
        List<Customer> customers = customerService.findAll();
        model.addAttribute("customers", customers);
        model.addAttribute("mode", "VIEW");
        return "customers";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("mode", "ADD");
        model.addAttribute("customers", customerService.findAll());
        return "customers";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.findById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    model.addAttribute("mode", "EDIT");
                    model.addAttribute("customers", customerService.findAll());
                    return "customers";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Customer not found");
                    return "redirect:/customers";
                });
    }

    @GetMapping("/delete/{id}")
    public String showDeleteForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.findById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    model.addAttribute("mode", "DELETE");
                    model.addAttribute("customers", customerService.findAll());
                    return "customers";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Customer not found");
                    return "redirect:/customers";
                });
    }

    @PostMapping("/save")
    public String saveCustomer(@ModelAttribute Customer customer, @RequestParam String mode, RedirectAttributes redirectAttributes) {
        if ("DELETE".equals(mode)) {
            customerService.deleteById(customer.getId());
            redirectAttributes.addFlashAttribute("message", "Customer deleted successfully");
        } else {
            customerService.save(customer);
            redirectAttributes.addFlashAttribute("message", "Customer saved successfully");
        }
        return "redirect:/customers";
    }

    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        customerService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Customer deleted successfully");
        return "redirect:/customers";
    }
}