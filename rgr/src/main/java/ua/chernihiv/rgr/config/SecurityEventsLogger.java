package ua.chernihiv.rgr.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Логування успішних і невдалих входів у систему.
 */
@Slf4j
@Component
public class SecurityEventsLogger {

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        log.info("Користувач '{}' успішно увійшов, ролі: {}",
                event.getAuthentication().getName(), event.getAuthentication().getAuthorities());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Невдала спроба входу користувача '{}'", event.getAuthentication().getName());
    }
}
