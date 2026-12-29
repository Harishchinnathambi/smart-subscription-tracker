
package com.harish.subscriptiontracker.service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.harish.subscriptiontracker.entity.Subscription;
import com.harish.subscriptiontracker.enums.BillingCycle;
import com.harish.subscriptiontracker.enums.SubscriptionStatus;
import com.harish.subscriptiontracker.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    // Constructor injection
    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    // Add subscription
    public Subscription addSubscription(Subscription subscription) {
        return subscriptionRepository.save(subscription);
    }

    // Get all subscriptions
    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    // Get subscription by ID
    public Optional<Subscription> getSubscriptionById(Long id) {
        return subscriptionRepository.findById(id);
    }

    // Delete subscription
    public boolean deleteSubscription(Long id) {
        if (subscriptionRepository.existsById(id)) {
            subscriptionRepository.deleteById(id);
            return true;
        }

        return false;
    }

    // Update subscription
    public Optional<Subscription> updateSubscription(
            Long id, Subscription updatedSubscription) {

        Optional<Subscription> existing = subscriptionRepository.findById(id);

        if (existing.isPresent()) {
            Subscription subscription = existing.get();

            subscription.setName(updatedSubscription.getName());
            subscription.setPrice(updatedSubscription.getPrice());
            subscription.setBillingCycle(updatedSubscription.getBillingCycle());
            subscription.setCategory(updatedSubscription.getCategory());
            subscription.setRenewalDate(updatedSubscription.getRenewalDate());
            subscription.setStatus(updatedSubscription.getStatus());

            return Optional.of(subscriptionRepository.save(subscription));
        }

        return Optional.empty();
    }

    // Calculate total monthly expenses
    public BigDecimal getMonthlyExpenses() {

        BigDecimal total = BigDecimal.ZERO;

        List<Subscription> subscriptions = subscriptionRepository.findAll();

        for (Subscription subscription : subscriptions) {

            if (subscription.getBillingCycle() == BillingCycle.MONTHLY
                    && subscription.getStatus() == SubscriptionStatus.ACTIVE) {

                total = total.add(subscription.getPrice());
            }
        }

        return total;
    }

    // Calculate total yearly expenses
    public BigDecimal getYearlyExpenses() {

        BigDecimal total = BigDecimal.ZERO;

        List<Subscription> subscriptions = subscriptionRepository.findAll();

        for (Subscription subscription : subscriptions) {

            if (subscription.getBillingCycle() == BillingCycle.YEARLY
                    && subscription.getStatus() == SubscriptionStatus.ACTIVE) {

                total = total.add(subscription.getPrice());
            }
        }

        return total;
    }

    // Get subscriptions renewing within the next 30 days
    public List<Subscription> getUpcomingRenewals() {

        LocalDate today = LocalDate.now();
        LocalDate next30Days = today.plusDays(30);

        List<Subscription> subscriptions = subscriptionRepository.findAll();

        List<Subscription> upcomingRenewals = new java.util.ArrayList<>();

        for (Subscription subscription : subscriptions) {

            if (subscription.getStatus() == SubscriptionStatus.ACTIVE
                    && !subscription.getRenewalDate().isBefore(today)
                    && !subscription.getRenewalDate().isAfter(next30Days)) {

                upcomingRenewals.add(subscription);
            }
        }

        return upcomingRenewals;
    }

    // Get subscriptions by status
    public List<Subscription> getSubscriptionsByStatus(SubscriptionStatus status) {
        return subscriptionRepository.findByStatus(status);
    }

    // Get subscriptions by category
    public List<Subscription> getSubscriptionsByCategory(String category) {
        return subscriptionRepository.findByCategory(category);
    }

    public List<Subscription> searchSubscriptionsByName(String name) {
        return subscriptionRepository.findByNameContainingIgnoreCase(name);
    }

    public Page<Subscription> getAllSubscriptions(Pageable pageable) {
        return subscriptionRepository.findAll(pageable);
    }
}
