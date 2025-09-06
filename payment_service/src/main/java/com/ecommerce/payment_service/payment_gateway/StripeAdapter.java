package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.model.Product;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import com.stripe.param.ProductCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class StripeAdapter implements PaymentGateway {
    @Value("${stripe.apikey}")
    private String apiKey;
    @Value("${stripe.payment-success-redirect-url}")
    private String paymentSuccessRedirectUrl;

    @PostConstruct
    public void init() {
        if (this.apiKey == null || this.apiKey.isBlank()) {
            throw new IllegalStateException("Stripe API key is not configured. Please set 'stripe.apikey' in application.properties");
        }
        Stripe.apiKey = this.apiKey;
    }


    @Override
    public String initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException {

// Set your secret key. Remember to switch to your live secret key in production.
// See your keys here: https://dashboard.stripe.com/apikeys

        System.out.println("StripeAdapter: InitiatePayment Order Id: " + orderId + ", Order.getOrderId: " + paymentOrderDetailsReqDto.getId());

        Stripe.apiKey = this.apiKey;

        ProductCreateParams productParams = ProductCreateParams.builder()
//                .setId("price_1234")
                .setName("Order Id: " + orderId + "OrderNumber: " + paymentOrderDetailsReqDto.getOrderNumber() + " Phone: " + phone)
                .setType(ProductCreateParams.Type.GOOD)
                .build();

        Product product = Product.create(productParams);

        Long amount = paymentOrderDetailsReqDto.getTotal().multiply(new BigDecimal(100)).longValueExact(); // Convert to cents

        PriceCreateParams params =
                PriceCreateParams.builder()
                        .setCurrency(paymentOrderDetailsReqDto.getCurrency())
                        .setUnitAmount(amount) // Amount in cents
                        .setProduct(product.getId())
                        .build();

        Price price = Price.create(params);

        // Create line items
        PaymentLinkCreateParams.LineItem lineItem = PaymentLinkCreateParams.LineItem.builder()
                .setPrice(price.getId()) // Replace with your actual Price ID
                .setQuantity(1L)
                .build();

        String paymentSuccessRedirectUrlReq = paymentSuccessRedirectUrl + "/order-confirmation?orderId=" + orderId +
                "&paymentStatus=SUCCESS";
        System.out.println("paymentSuccessRedirectUrl: " + paymentSuccessRedirectUrlReq);

        // Build the after completion redirect configuration
        PaymentLinkCreateParams.AfterCompletion.Redirect redirect =
                PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
//                        .setUrl("https://19da0a05bea5.ngrok-free.app/order-confirmation?orderId=" + orderId + "&paymentStatus=SUCCESS") // Replace with your actual redirect URL
                        .setUrl(paymentSuccessRedirectUrlReq)
                        .build();

        PaymentLinkCreateParams.AfterCompletion afterCompletion =
                PaymentLinkCreateParams.AfterCompletion.builder()
                        .setType(PaymentLinkCreateParams.AfterCompletion.Type.REDIRECT)
                        .setRedirect(redirect)
                        .build();

        // Create payment link
        PaymentLinkCreateParams linkParams = PaymentLinkCreateParams.builder()
                .addLineItem(lineItem)
                .setAfterCompletion(afterCompletion)
                .build();


        PaymentLink paymentLink = PaymentLink.create(linkParams);

        // Print the payment link URL
        System.out.println(paymentLink.toString());
        System.out.println(paymentLink.getMetadata());

        return paymentLink.getUrl();
    }

    @Override
    public PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException {
        return null;
    }


}
