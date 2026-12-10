package ua.chernihiv.rgr.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ua.chernihiv.rgr.model.Championship;
import ua.chernihiv.rgr.model.Team;
import ua.chernihiv.rgr.repository.ChampionshipRepository;
import ua.chernihiv.rgr.repository.TeamRepository;

import java.util.List;

/**
 * REST API для команд: /api/teams
 */
@Slf4j
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamRepository repository;
    private final ChampionshipRepository championshipRepository;

    @GetMapping
    public List<Team> getAll() {
        return repository.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    public Team getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Team create(@RequestBody Team team) {
        team.setId(null);
        team.setChampionship(findChampionship(team));
        Team saved = repository.save(team);
        log.info("Додано команду id={} «{}»", saved.getId(), saved.getName());
        return saved;
    }

    @PutMapping("/{id}")
    public Team update(@PathVariable Long id, @RequestBody Team team) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        team.setId(id);
        team.setChampionship(findChampionship(team));
        Team saved = repository.save(team);
        log.info("Оновлено команду id={}", id);
        return saved;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
        log.info("Видалено команду id={} разом з її учасниками", id);
    }

    // Перевіряємо, що вказаний чемпіонат існує
    private Championship findChampionship(Team team) {
        if (team.getChampionship() == null || team.getChampionship().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не вказано чемпіонат");
        }
        Long championshipId = team.getChampionship().getId();
        return championshipRepository.findById(championshipId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Чемпіонат з id=" + championshipId + " не існує"));
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Команду з id=" + id + " не знайдено");
    }
}
