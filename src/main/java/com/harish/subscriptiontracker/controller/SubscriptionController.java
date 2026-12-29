
package com.harish.subscriptiontracker.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.harish.subscriptiontracker.entity.Subscription;
import com.harish.subscriptiontracker.service.SubscriptionService;
import com.harish.subscriptiontracker.enums.SubscriptionStatus;

import java.util.Optional;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // Add a subscription
    @PostMapping
    public Subscription addSubscription(@Valid @RequestBody Subscription subscription) {
        return subscriptionService.addSubscription(subscription);
    }

    // Get all subscriptions
    @GetMapping
    public List<Subscription> getAllSubscriptions() {
        return subscriptionService.getAllSubscriptions();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subscription> updateSubscription(
            @PathVariable Long id,
            @Valid @RequestBody Subscription subscription) {

        Optional<Subscription> updated = subscriptionService.updateSubscription(id, subscription);

        if (updated.isPresent()) {
            return ResponseEntity.ok(updated.get());
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {

        boolean deleted = subscriptionService.deleteSubscription(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subscription> getSubscriptionById(
            @PathVariable Long id) {

        Optional<Subscription> subscription = subscriptionService.getSubscriptionById(id);

        if (subscription.isPresent()) {
            return ResponseEntity.ok(subscription.get());
        }

        return ResponseEntity.notFound().build();
    }

    // Get total monthly expenses
    @GetMapping("/expenses/monthly")
    public BigDecimal getMonthlyExpenses() {
        return subscriptionService.getMonthlyExpenses();
    }

    // Get total yearly expenses
    @GetMapping("/expenses/yearly")
    public BigDecimal getYearlyExpenses() {
        return subscriptionService.getYearlyExpenses();
    }

    // Get subscriptions renewing within the next 30 days
    @GetMapping("/upcoming")
    public List<Subscription> getUpcomingRenewals() {
        return subscriptionService.getUpcomingRenewals();
    }

    // Get subscriptions by status
    @GetMapping("/status/{status}")
    public List<Subscription> getSubscriptionsByStatus(
            @PathVariable SubscriptionStatus status) {

        return subscriptionService.getSubscriptionsByStatus(status);
    }

    // Get subscriptions by category
    @GetMapping("/category/{category}")
    public List<Subscription> getSubscriptionsByCategory(
            @PathVariable String category) {

        return subscriptionService.getSubscriptionsByCategory(category);
    }

    @GetMapping("/search")
    public List<Subscription> searchSubscriptionsByName(
            @RequestParam String name) {
        return subscriptionService.searchSubscriptionsByName(name);
    }

    @GetMapping("/page")
    public Page<Subscription> getSubscriptionsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return subscriptionService.getAllSubscriptions(pageable);
    }

}
