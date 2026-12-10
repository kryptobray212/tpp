package ua.chernihiv.rgr.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ua.chernihiv.rgr.repository.AppUserRepository;

/**
 * Завантаження користувача з таблиці USERS для авторизації.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        log.info("Спроба входу користувача '{}'", username);
        return userRepository.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles(user.getRole())
                        .build())
                .orElseThrow(() -> {
                    log.warn("Користувача '{}' не знайдено", username);
                    return new UsernameNotFoundException("Користувача не знайдено: " + username);
                });
    }
}
