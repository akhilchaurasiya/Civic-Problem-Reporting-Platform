package com.techm.cprp.controller;

import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.razorpay.Order;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.Payment;
import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.service.PaymentService;
import com.techm.cprp.service.PdfService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final IssueRepository issueRepository;
    private final PdfService pdfService;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;

    public PaymentController(PaymentService paymentService,
                             IssueRepository issueRepository,PdfService pdfService,
                             @Value("${razorpay.key_id}") String keyId,
                             @Value("${razorpay.key_secret}") String keySecret) {
        this.paymentService = paymentService;
        this.issueRepository = issueRepository;
        this.pdfService = pdfService;
        this.razorpayKeyId = keyId;
        this.razorpayKeySecret = keySecret;
    }

    /**
     * Display the payments panel data (we still serve via /payments but your UI uses /issues?view=payments).
     * For safety we keep this method so it can be used standalone if needed.
     */
    @GetMapping
    public String paymentsPage(Model model, HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) return "redirect:/signin";

        model.addAttribute("myIssues", issueRepository.findByReportedById(logged.getId()));
        model.addAttribute("payments", paymentService.findByUser(logged));

        // If you navigate here directly it will render the general payments page (optional)
        return "pages/user-payments"; // optional page - you keep or redirect to /issues
    }

    /**
     * Called from the issues page when user clicks "Proceed to pay".
     * Creates Razorpay order and shows payment-checkout page that opens the Razorpay modal.
     */
    @PostMapping("/create")
    public String createPayment(@RequestParam Long issueId, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) {
            return "redirect:/signin";
        }

        // verify the issue belongs to the user (optional)
        Optional<Issue> issueOpt = issueRepository.findById(issueId);
        if (issueOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Issue not found");
            return "redirect:/issues?view=payments";
        }
        Issue issue = issueOpt.get();

        try {
            Order order = paymentService.createRazorpayOrder(issueId, logged);

            model.addAttribute("orderId", order.get("id"));
            model.addAttribute("amount", order.get("amount")); // paise
            model.addAttribute("currency", order.get("currency"));
            model.addAttribute("issueId", issueId);
            model.addAttribute("issueTitle", issue.getTitle());
            model.addAttribute("displayName", logged.getUsername() == null ? logged.getEmail() : logged.getUsername());
            model.addAttribute("payerEmail", logged.getEmail());
            model.addAttribute("razorpayKeyId", razorpayKeyId);

            return "pages/payment-checkout";
        } catch (RazorpayException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create payment order: " + e.getMessage());
            return "redirect:/issues?view=payments";
        }
    }

    /**
     * Confirm handler invoked by the hidden form in checkout page after a successful payment.
     * We verify signature then persist the payment record and redirect user back to issues payments panel.
     */
    @PostMapping("/confirm")
    public String confirmPayment(@RequestParam("razorpay_payment_id") String razorpayPaymentId,
                                 @RequestParam("razorpay_order_id") String razorpayOrderId,
                                 @RequestParam("razorpay_signature") String razorpaySignature,
                                 @RequestParam("issueId") Long issueId,
                                 HttpSession session,
                                 RedirectAttributes red) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) return "redirect:/signin";

        Optional<Issue> issueOpt = issueRepository.findById(issueId);
        if (issueOpt.isEmpty()) {
            red.addFlashAttribute("error", "Issue not found");
            return "redirect:/issues?view=payments";
        }
        Issue issue = issueOpt.get();

        try {
            // ✅ Wrap params in JSONObject (not Map)
            JSONObject params = new JSONObject();
            params.put("razorpay_payment_id", razorpayPaymentId);
            params.put("razorpay_order_id", razorpayOrderId);
            params.put("razorpay_signature", razorpaySignature);

            // Verify signature using Razorpay SDK
            Utils.verifyPaymentSignature(params, razorpayKeySecret);

            // Save payment if verification succeeds
            paymentService.savePaymentRecord(razorpayPaymentId, "RAZORPAY", logged, issue);

            red.addFlashAttribute("success", "Payment successful for issue: " + issue.getTitle());
            return "redirect:/issues?view=payments";
        } catch (Exception ex) {
            ex.printStackTrace();
            red.addFlashAttribute("error", "Payment verification failed: " + ex.getMessage());
            return "redirect:/issues?view=payments";
        }
    }
    
    /**
     * Generate and stream PDF receipt for a payment.
     * Accessible at: GET /payments/receipt/{paymentId}
     */
    @GetMapping("/receipt/{paymentId}")
    public ResponseEntity<byte[]> viewReceipt(@PathVariable("paymentId") Long paymentId, HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) {
            // redirect to signin if not logged in
            return ResponseEntity.status(302).header("Location", "/signin").build();
        }

        // load payment (make sure your PaymentService has findById returning Optional<Payment>)
        Optional<Payment> paymentOpt = paymentService.findById(paymentId);
        if (paymentOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Payment payment = paymentOpt.get();

        // authorization: only payer or ADMIN can view
        boolean allowed = (payment.getPaidBy() != null && payment.getPaidBy().getId() == logged.getId())
                          || logged.getRole() == Role.ADMIN;
        if (!allowed) {
            return ResponseEntity.status(403).build();
        }

        // prepare variables and generate PDF
        Map<String, Object> vars = Map.of("payment", payment);
        byte[] pdfBytes = pdfService.generatePdf("payment/receipt", vars);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("receipt-" + paymentId + ".pdf").build());

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}
