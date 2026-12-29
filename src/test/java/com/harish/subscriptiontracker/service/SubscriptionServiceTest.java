
package com.harish.subscriptiontracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.harish.subscriptiontracker.entity.Subscription;
import com.harish.subscriptiontracker.enums.BillingCycle;
import com.harish.subscriptiontracker.enums.SubscriptionStatus;
import com.harish.subscriptiontracker.repository.SubscriptionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private SubscriptionService subscriptionService;


    // Test 1: Get all subscriptions
    @Test
    void getAllSubscriptionsShouldReturnAllSubscriptions() {

        when(subscriptionRepository.findAll())
                .thenReturn(List.of(new Subscription()));

        var result = subscriptionService.getAllSubscriptions();

        assertEquals(1, result.size());
        verify(subscriptionRepository).findAll();
    }


    // Test 2: Add a subscription
    @Test
    void addSubscriptionShouldSaveSubscription() {

        Subscription subscription = new Subscription();
        subscription.setName("YouTube Premium");

        when(subscriptionRepository.save(subscription))
                .thenReturn(subscription);

        Subscription result = subscriptionService.addSubscription(subscription);

        assertNotNull(result);
        assertEquals("YouTube Premium", result.getName());

        verify(subscriptionRepository).save(subscription);
    }


    // Test 3: Delete an existing subscription
    @Test
    void deleteSubscriptionShouldReturnTrueWhenSubscriptionExists() {

        Long id = 1L;

        when(subscriptionRepository.existsById(id))
                .thenReturn(true);

        boolean result = subscriptionService.deleteSubscription(id);

        assertTrue(result);

        verify(subscriptionRepository).existsById(id);
        verify(subscriptionRepository).deleteById(id);
    }


    // Test 4: Delete a non-existing subscription
    @Test
    void deleteSubscriptionShouldReturnFalseWhenSubscriptionDoesNotExist() {

        Long id = 999L;

        when(subscriptionRepository.existsById(id))
                .thenReturn(false);

        boolean result = subscriptionService.deleteSubscription(id);

        assertFalse(result);

        verify(subscriptionRepository).existsById(id);
        verify(subscriptionRepository, never()).deleteById(id);
    }


    // Test 5: Get subscription by ID
    @Test
    void getSubscriptionByIdShouldReturnSubscriptionWhenFound() {

        Long id = 1L;

        Subscription subscription = new Subscription();
        subscription.setName("Netflix");

        when(subscriptionRepository.findById(id))
                .thenReturn(Optional.of(subscription));

        Optional<Subscription> result =
                subscriptionService.getSubscriptionById(id);

        assertTrue(result.isPresent());
        assertEquals("Netflix", result.get().getName());

        verify(subscriptionRepository).findById(id);
    }


    // Test 6: Update subscription
    @Test
    void updateSubscriptionShouldUpdateExistingSubscription() {

        Long id = 1L;

        Subscription existing = new Subscription();
        existing.setName("Netflix");

        Subscription updated = new Subscription();
        updated.setName("Netflix Premium");
        updated.setPrice(new BigDecimal("999.00"));
        updated.setBillingCycle(BillingCycle.MONTHLY);
        updated.setCategory("Entertainment");
        updated.setRenewalDate(LocalDate.now().plusDays(10));
        updated.setStatus(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findById(id))
                .thenReturn(Optional.of(existing));

        when(subscriptionRepository.save(existing))
                .thenReturn(existing);

        Optional<Subscription> result =
                subscriptionService.updateSubscription(id, updated);

        assertTrue(result.isPresent());
        assertEquals("Netflix Premium", result.get().getName());
        assertEquals(new BigDecimal("999.00"), result.get().getPrice());

        verify(subscriptionRepository).save(existing);
    }


    // Test 7: Calculate monthly expenses
    @Test
    void getMonthlyExpensesShouldReturnActiveMonthlyExpenses() {

        Subscription first = new Subscription();
        first.setPrice(new BigDecimal("100.00"));
        first.setBillingCycle(BillingCycle.MONTHLY);
        first.setStatus(SubscriptionStatus.ACTIVE);

        Subscription second = new Subscription();
        second.setPrice(new BigDecimal("200.00"));
        second.setBillingCycle(BillingCycle.MONTHLY);
        second.setStatus(SubscriptionStatus.ACTIVE);

        Subscription yearly = new Subscription();
        yearly.setPrice(new BigDecimal("500.00"));
        yearly.setBillingCycle(BillingCycle.YEARLY);
        yearly.setStatus(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findAll())
                .thenReturn(List.of(first, second, yearly));

        BigDecimal result = subscriptionService.getMonthlyExpenses();

        assertEquals(new BigDecimal("300.00"), result);
    }


    // Test 8: Calculate yearly expenses
    @Test
    void getYearlyExpensesShouldReturnActiveYearlyExpenses() {

        Subscription first = new Subscription();
        first.setPrice(new BigDecimal("1000.00"));
        first.setBillingCycle(BillingCycle.YEARLY);
        first.setStatus(SubscriptionStatus.ACTIVE);

        Subscription monthly = new Subscription();
        monthly.setPrice(new BigDecimal("200.00"));
        monthly.setBillingCycle(BillingCycle.MONTHLY);
        monthly.setStatus(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findAll())
                .thenReturn(List.of(first, monthly));

        BigDecimal result = subscriptionService.getYearlyExpenses();

        assertEquals(new BigDecimal("1000.00"), result);
    }


    // Test 9: Find upcoming renewals
    @Test
    void getUpcomingRenewalsShouldReturnActiveSubscriptionsWithin30Days() {

        Subscription upcoming = new Subscription();
        upcoming.setName("Netflix");
        upcoming.setRenewalDate(LocalDate.now().plusDays(5));
        upcoming.setStatus(SubscriptionStatus.ACTIVE);

        Subscription cancelled = new Subscription();
        cancelled.setName("Spotify");
        cancelled.setRenewalDate(LocalDate.now().plusDays(5));
        cancelled.setStatus(SubscriptionStatus.CANCELLED);

        Subscription farAway = new Subscription();
        farAway.setName("Amazon Prime");
        farAway.setRenewalDate(LocalDate.now().plusDays(45));
        farAway.setStatus(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findAll())
                .thenReturn(List.of(upcoming, cancelled, farAway));

        List<Subscription> result =
                subscriptionService.getUpcomingRenewals();

        assertEquals(1, result.size());
        assertEquals("Netflix", result.get(0).getName());
    }


    // Test 10: Filter subscriptions by status
    @Test
    void getSubscriptionsByStatusShouldReturnMatchingSubscriptions() {

        Subscription subscription = new Subscription();
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findByStatus(SubscriptionStatus.ACTIVE))
                .thenReturn(List.of(subscription));

        List<Subscription> result =
                subscriptionService.getSubscriptionsByStatus(
                        SubscriptionStatus.ACTIVE);

        assertEquals(1, result.size());
        assertEquals(SubscriptionStatus.ACTIVE, result.get(0).getStatus());
    }


    // Test 11: Filter subscriptions by category
    @Test
    void getSubscriptionsByCategoryShouldReturnMatchingSubscriptions() {

        Subscription subscription = new Subscription();
        subscription.setName("Netflix");
        subscription.setCategory("Entertainment");

        when(subscriptionRepository.findByCategory("Entertainment"))
                .thenReturn(List.of(subscription));

        List<Subscription> result =
                subscriptionService.getSubscriptionsByCategory("Entertainment");

        assertEquals(1, result.size());
        assertEquals("Entertainment", result.get(0).getCategory());
    }


    // Test 12: Search subscriptions by name
    @Test
    void searchSubscriptionsByNameShouldReturnMatchingSubscriptions() {

        Subscription subscription = new Subscription();
        subscription.setName("Netflix");

        when(subscriptionRepository.findByNameContainingIgnoreCase("net"))
                .thenReturn(List.of(subscription));

        List<Subscription> result =
                subscriptionService.searchSubscriptionsByName("net");

        assertEquals(1, result.size());
        assertEquals("Netflix", result.get(0).getName());
    }


    // Test 13: Get subscriptions with pagination and sorting
    @Test
    void getAllSubscriptionsWithPaginationShouldReturnRequestedPage() {

        Subscription subscription = new Subscription();
        subscription.setName("Netflix");

        Pageable pageable = PageRequest.of(
                0, 5, Sort.by("price").descending());

        Page<Subscription> expectedPage =
                new PageImpl<>(List.of(subscription));

        when(subscriptionRepository.findAll(pageable))
                .thenReturn(expectedPage);

        Page<Subscription> result =
                subscriptionService.getAllSubscriptions(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Netflix", result.getContent().get(0).getName());

        verify(subscriptionRepository).findAll(pageable);
    }
}
