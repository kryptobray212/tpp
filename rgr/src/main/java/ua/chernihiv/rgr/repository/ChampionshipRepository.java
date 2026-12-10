package ua.chernihiv.rgr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chernihiv.rgr.model.Championship;

public interface ChampionshipRepository extends JpaRepository<Championship, Long> {
}
