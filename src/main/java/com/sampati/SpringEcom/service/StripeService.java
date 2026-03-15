package com.sampati.SpringEcom.service;

import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.apiKey}")
    private String apiKey;

  //  @Value("${app.baseUrl}")
    //private String baseUrl;

    @PostConstruct
    public void init() {
        Stripe.apiKey = apiKey;
    }

    public Session createCheckoutSession(List<LineItem> items, String successUrl, String cancelUrl, String sessionIdForClientReference) throws Exception {

        List<SessionCreateParams.LineItem> stripeItems = new ArrayList<>();
        for (LineItem li : items) {
            SessionCreateParams.LineItem.PriceData.ProductData productData =
                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName(li.getName())
                            .build();

            SessionCreateParams.LineItem.PriceData priceData =
                    SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("inr") // change currency if needed
                            .setUnitAmount(li.getUnitAmount()) // in paise if INR (i.e. amount * 100)
                            .setProductData(productData)
                            .build();

            SessionCreateParams.LineItem stripeLineItem = SessionCreateParams.LineItem.builder()
                    .setPriceData(priceData)
                    .setQuantity(Long.valueOf(li.getQuantity()))
                    .build();

            stripeItems.add(stripeLineItem);
        }

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .addAllLineItem(stripeItems)
                // optional: set metadata or client_reference_id
                .setClientReferenceId(sessionIdForClientReference)
                .build();

        return Session.create(params);
    }

    public Session retrieveSession(String sessionId) throws Exception {
        return Session.retrieve(sessionId);
    }

    // Simple DTO used inside this service
    public static class LineItem {
        private String name;
        private Long unitAmount; // in smallest currency unit (paise)
        private int quantity;
        public LineItem(String name, Long unitAmount, int quantity) {
            this.name = name; this.unitAmount = unitAmount; this.quantity = quantity;
        }
        public String getName(){return name;}
        public Long getUnitAmount(){return unitAmount;}
        public int getQuantity(){return quantity;}
    }
}
