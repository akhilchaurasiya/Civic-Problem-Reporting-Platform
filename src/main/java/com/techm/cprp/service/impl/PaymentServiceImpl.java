package com.techm.cprp.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.Payment;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.repository.PaymentRepository;
import com.techm.cprp.service.PaymentService;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final IssueRepository issueRepository;
    private final RazorpayClient razorpayClient;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              IssueRepository issueRepository,
                              @Value("${razorpay.key_id}") String keyId,
                              @Value("${razorpay.key_secret}") String keySecret) throws RazorpayException {
        this.paymentRepository = paymentRepository;
        this.issueRepository = issueRepository;
        this.razorpayKeyId = keyId;
        this.razorpayKeySecret = keySecret;
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    /**
     * Create Razorpay Order (amount in paise).
     */
    @Override
    public Order createRazorpayOrder(Long issueId, User user) throws RazorpayException {
        Optional<Issue> issueOpt = issueRepository.findById(issueId);
        if (issueOpt.isEmpty()) {
            throw new RuntimeException("Issue not found");
        }
        Issue issue = issueOpt.get();

        JSONObject options = new JSONObject();
        // fixed amount: 500 INR -> 50000 paise
        options.put("amount", 500 * 100);
        options.put("currency", "INR");
        options.put("receipt", "txn_issue_" + issue.getId() + "_" + System.currentTimeMillis());
        options.put("payment_capture", 1); // auto capture

        Order order = razorpayClient.orders.create(options);
        return order;
    }

    /**
     * Save our Payment entity record after a successful payment.
     */
    @Override
    public Payment savePaymentRecord(String transactionId, String method, User user, Issue issue) {
        Payment p = new Payment();
        p.setAmount(500); // rupees
        p.setTransactionId(transactionId);
        p.setPaymentMethod(method);
        p.setPaidAt(LocalDateTime.now());
        p.setConfirmed(true);
        p.setPaidBy(user);
        p.setIssue(issue);

        // save and return
        return paymentRepository.save(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findByUser(User user) {
        return paymentRepository.findByPaidBy(user);
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }
    
    // expose the key id & secret if needed
    public String getRazorpayKeyId() { return this.razorpayKeyId; }
    public String getRazorpayKeySecret() { return this.razorpayKeySecret; }
}
