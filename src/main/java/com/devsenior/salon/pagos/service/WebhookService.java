package com.devsenior.salon.pagos.service;
import java.time.LocalDateTime;

import com.devsenior.salon.salon.model.TipoPlan;
import com.stripe.StripeClient;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.devsenior.salon.pagos.model.EventoStripe;
import com.devsenior.salon.pagos.repository.EventoStripeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.pagos.repository.SuscripcionRepository;

import com.stripe.model.checkout.Session;
import com.stripe.model.StripeObject;
import com.devsenior.salon.pagos.model.TipoCompra;
import com.devsenior.salon.pagos.model.Suscripcion;
import com.devsenior.salon.pagos.model.EstadoSuscripcion;
import com.devsenior.salon.salon.model.Salon;

@Service
public class WebhookService {

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    private final StripeClient stripeClient;
    private final EventoStripeRepository eventoStripeRepository;
    private final SalonRepository salonRepository;

    private final SuscripcionRepository suscripcionRepository;

    public WebhookService(
            StripeClient stripeClient,
            EventoStripeRepository eventoStripeRepository,
            SalonRepository salonRepository,
            SuscripcionRepository suscripcionRepository) {

        this.stripeClient = stripeClient;
        this.eventoStripeRepository = eventoStripeRepository;
        this.salonRepository = salonRepository;
        this.suscripcionRepository = suscripcionRepository;
    }


    @Transactional
    public void procesar(String payload, String firma)
            throws SignatureVerificationException {
        Event event = stripeClient.constructEvent(payload, firma, webhookSecret);

        if (eventoStripeRepository.existsByStripeEventId(event.getId())) {
            return;
        }

        EventoStripe evento = new EventoStripe();
        evento.setStripeEventId(event.getId());
        evento.setTipo(event.getType());
        evento.setRecibidoEn(LocalDateTime.now());
        eventoStripeRepository.save(evento);

        if ("checkout.session.completed".equals(event.getType())) {

            StripeObject stripeObject =
                    event.getDataObjectDeserializer()
                            .getObject()
                            .orElseThrow();

            Session session = (Session) stripeObject;

            Long salonId = Long.valueOf(
                    session.getMetadata().get("salonId"));

            TipoCompra tipoCompra = TipoCompra.valueOf(
                    session.getMetadata().get("tipoCompra"));

            Salon salon = salonRepository.findById(salonId)
                    .orElseThrow();

            // si compra suscripcion premium

            if (tipoCompra == TipoCompra.SUSCRIPCION_PREMIUM) {

                Suscripcion suscripcion =
                        suscripcionRepository
                                .findBySalonId(salonId)
                                .orElseGet(Suscripcion::new);

                suscripcion.setSalon(salon);
                suscripcion.setEstado(
                        EstadoSuscripcion.ACTIVA);

                suscripcion.setStripeCustomerId(
                        session.getCustomer());

                suscripcion.setStripeSubscriptionId(
                        String.valueOf(session.getSubscription()));

                suscripcion.setFechaInicio(
                        LocalDateTime.now());

                suscripcionRepository.save(
                        suscripcion);

                salon.setPlan(TipoPlan.PRO);

                salon.setCreditosIa(
                        salon.getCreditosIa() + 300);

                salonRepository.save(salon);

                salon.setPlan(TipoPlan.PRO);

                salon.setCreditosIa(
                        salon.getCreditosIa() + 300);

                salonRepository.save(salon);
            }

            // si compra creditos

            if (tipoCompra == TipoCompra.PAQUETE_CREDITOS) {

                salon.setCreditosIa(
                        salon.getCreditosIa() + 200);

                salonRepository.save(salon);
            }
        }

    if ("customer.subscription.deleted".equals(event.getType())) {

                StripeObject stripeObject =
                        event.getDataObjectDeserializer()
                                .getObject()
                                .orElseThrow();

                com.stripe.model.Subscription subscription =
                        (com.stripe.model.Subscription) stripeObject;

                String subscriptionId =
                        subscription.getId();

                Suscripcion suscripcion =
                        suscripcionRepository
                                .findByStripeSubscriptionId(
                                        subscriptionId)
                                .orElseThrow();

                Salon salon =
                        suscripcion.getSalon();

                salon.setPlan(TipoPlan.GRATIS);

                salonRepository.save(salon);

                suscripcion.setEstado(
                        EstadoSuscripcion.CANCELADA);

                suscripcionRepository.save(
                        suscripcion);
            }
        }
    }
