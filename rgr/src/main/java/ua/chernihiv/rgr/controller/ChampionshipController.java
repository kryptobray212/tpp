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
import ua.chernihiv.rgr.repository.ChampionshipRepository;

import java.util.List;

/**
 * REST API для чемпіонатів: /api/championships
 */
@Slf4j
@RestController
@RequestMapping("/api/championships")
@RequiredArgsConstructor
public class ChampionshipController {

    private final ChampionshipRepository repository;

    @GetMapping
    public List<Championship> getAll() {
        return repository.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    public Championship getById(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Championship create(@RequestBody Championship championship) {
        championship.setId(null);
        Championship saved = repository.save(championship);
        log.info("Додано чемпіонат id={} «{}»", saved.getId(), saved.getName());
        return saved;
    }

    @PutMapping("/{id}")
    public Championship update(@PathVariable Long id, @RequestBody Championship championship) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        championship.setId(id);
        Championship saved = repository.save(championship);
        log.info("Оновлено чемпіонат id={}", id);
        return saved;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
        log.info("Видалено чемпіонат id={} разом з його командами", id);
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Чемпіонат з id=" + id + " не знайдено");
    }
}
