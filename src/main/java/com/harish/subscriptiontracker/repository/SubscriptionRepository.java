
package com.harish.subscriptiontracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.harish.subscriptiontracker.entity.Subscription;
import com.harish.subscriptiontracker.enums.SubscriptionStatus;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {

    // Find subscriptions by status
    List<Subscription> findByStatus(SubscriptionStatus status);

    // Find subscriptions by category
    List<Subscription> findByCategory(String category);

    List<Subscription> findByNameContainingIgnoreCase(String name);

}
