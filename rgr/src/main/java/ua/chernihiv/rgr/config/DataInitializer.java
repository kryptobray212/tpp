package ua.chernihiv.rgr.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ua.chernihiv.rgr.model.AppUser;
import ua.chernihiv.rgr.model.Championship;
import ua.chernihiv.rgr.model.InitFlag;
import ua.chernihiv.rgr.model.Participant;
import ua.chernihiv.rgr.model.Team;
import ua.chernihiv.rgr.repository.AppUserRepository;
import ua.chernihiv.rgr.repository.ChampionshipRepository;
import ua.chernihiv.rgr.repository.InitFlagRepository;
import ua.chernihiv.rgr.repository.ParticipantRepository;
import ua.chernihiv.rgr.repository.TeamRepository;

import java.time.LocalDateTime;

/**
 * Ініціалізація бази даних початковими даними при першому запуску.
 * Факт ініціалізації зберігається в сервісній таблиці app_init.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final InitFlagRepository initFlagRepository;
    private final ChampionshipRepository championshipRepository;
    private final TeamRepository teamRepository;
    private final ParticipantRepository participantRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (initFlagRepository.count() > 0) {
            log.info("База даних уже проініціалізована, початкові дані не додаються");
            return;
        }
        log.info("Перший запуск: заповнення бази даних початковими даними");

        Championship kubok = championshipRepository.save(
                new Championship(null, "Кубок Чернігова", 2026, "Чернігів"));
        Championship ukraine = championshipRepository.save(
                new Championship(null, "Чемпіонат України", 2026, "Київ"));

        Team znavtsi = teamRepository.save(new Team(null, "Знавці", "Чернігів", kubok));
        Team erudyty = teamRepository.save(new Team(null, "Ерудити", "Ніжин", kubok));
        Team sfinks = teamRepository.save(new Team(null, "Сфінкс", "Київ", ukraine));

        participantRepository.save(new Participant(null, "Дмитро", "Лівер", "капітан", znavtsi));
        participantRepository.save(new Participant(null, "Олена", "Коваль", "гравець", znavtsi));
        participantRepository.save(new Participant(null, "Андрій", "Мельник", "капітан", erudyty));
        participantRepository.save(new Participant(null, "Ірина", "Бондар", "гравець", erudyty));
        participantRepository.save(new Participant(null, "Максим", "Ткаченко", "капітан", sfinks));

        // Паролі зберігаються закодованими в base64
        userRepository.save(new AppUser(null, "admin", passwordEncoder.encode("admin"), "ADMIN"));
        userRepository.save(new AppUser(null, "user", passwordEncoder.encode("user"), "USER"));

        InitFlag flag = new InitFlag();
        flag.setInitializedAt(LocalDateTime.now());
        initFlagRepository.save(flag);

        log.info("Додано: чемпіонатів {}, команд {}, учасників {}, користувачів {}",
                championshipRepository.count(), teamRepository.count(),
                participantRepository.count(), userRepository.count());
    }
}
