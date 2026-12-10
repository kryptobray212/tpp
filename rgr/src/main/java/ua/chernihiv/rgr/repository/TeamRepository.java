package ua.chernihiv.rgr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chernihiv.rgr.model.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {
}
