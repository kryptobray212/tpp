package ua.chernihiv.rgr.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Сервісна таблиця: запис-флаг про те, що база вже проініціалізована.
 */
@Entity
@Table(name = "app_init")
@Getter
@Setter
@NoArgsConstructor
public class InitFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime initializedAt;
}
