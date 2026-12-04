package com.devsenior.salon.pagos.config;
import com.stripe.StripeClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Bean
    public StripeClient stripeClient() {

        System.out.println("STRIPE SDK API VERSION = " + com.stripe.Stripe.API_VERSION);

        System.out.println("[" + secretKey + "]");
        System.out.println("LEN=" + secretKey.length());

        return new StripeClient(secretKey.trim());
    }

}