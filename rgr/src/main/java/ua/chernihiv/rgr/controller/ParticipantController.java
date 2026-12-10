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
import ua.chernihiv.rgr.model.Participant;
import ua.chernihiv.rgr.model.Team;
import ua.chernihiv.rgr.repository.ParticipantRepository;
import ua.chernihiv.rgr.repository.TeamRepository;

import java.util.List;

/**
 * REST API для учасників: /api/participants
 */
@Slf4j
@RestController
@RequestMapping("/api/participants")
@RequiredArgsConstructor
public class ParticipantController {

    private final ParticipantRepository repository;
    private final TeamRepository teamRepository;

    @GetMapping
    public List<Participant> getAll() {
        return repository.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    public Participant getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Participant create(@RequestBody Participant participant) {
        participant.setId(null);
        participant.setTeam(findTeam(participant));
        Participant saved = repository.save(participant);
        log.info("Додано учасника id={} {} {}", saved.getId(), saved.getFirstName(), saved.getLastName());
        return saved;
    }

    @PutMapping("/{id}")
    public Participant update(@PathVariable Long id, @RequestBody Participant participant) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        participant.setId(id);
        participant.setTeam(findTeam(participant));
        Participant saved = repository.save(participant);
        log.info("Оновлено учасника id={}", id);
        return saved;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
        log.info("Видалено учасника id={}", id);
    }

    // Перевіряємо, що вказана команда існує
    private Team findTeam(Participant participant) {
        if (participant.getTeam() == null || participant.getTeam().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Не вказано команду");
        }
        Long teamId = participant.getTeam().getId();
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Команда з id=" + teamId + " не існує"));
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Учасника з id=" + id + " не знайдено");
    }
}
