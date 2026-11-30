package com.techm.cprp.service;

import com.razorpay.Order;

import com.razorpay.RazorpayException;
import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.Payment;
import com.techm.cprp.entity.User;

import java.util.List;
import java.util.Optional;

public interface PaymentService {

	/**
     * Creates a Razorpay order for the given issue and returns the Razorpay Order object.
     * Amount is returned in paise inside the Order object.
     */
    Order createRazorpayOrder(Long issueId, User payer) throws RazorpayException;

    /**
     * Persist a successful payment record in DB (our Payment entity).
     * Returns persisted Payment entity.
     */
    Payment savePaymentRecord(String transactionId, String method, User payer, Issue issue);

    List<Payment> findByUser(User user);
    Optional<Payment> findById(Long id);
}

