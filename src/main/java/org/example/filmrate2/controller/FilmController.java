package org.example.filmrate2.controller;

import org.example.filmrate2.models.Film;
import org.example.filmrate2.services.FilmService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/films")
public class FilmController {
    private static final Logger log = LoggerFactory.getLogger(FilmController.class);
    private final FilmService filmService;

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public List<Film> allFilms() {
        log.debug("Запрос списка всех фильмов");
        return filmService.findAll();
    }

    @GetMapping("/popular")
    public List<Film> popularFilms(@RequestParam(defaultValue = "10") int count) {
        log.debug("Запрос топ-{} популярных фильмов", count);
        return filmService.getPopular(count);
    }

    @GetMapping("/{id}")
    public Film filmById(@PathVariable int id) {
        log.debug("Запрос фильма с id={}", id);
        return filmService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Film createFilm(@RequestBody Film film) {
        log.debug("Добавление фильма: {}", film != null ? film.getName() : null);
        return filmService.addFilm(film);
    }

    @PutMapping
    public Film updateFilm(@RequestBody Film film) {
        log.debug("Обновление фильма с id={}", film != null ? film.getId() : null);
        return filmService.updateFilm(film);
    }

    @DeleteMapping("/{id}")
    public void deleteFilm(@PathVariable int id) {
        log.debug("Удаление фильма с id={}", id);
        filmService.deleteFilm(id);
    }

    @PutMapping("/{id}/like/{userId}")
    public Film addLikeOnFilm(@PathVariable int id, @PathVariable int userId) {
        log.debug("Добавление лайка фильму id={} от пользователя userId={}", id, userId);
        return filmService.addLike(id, userId);
    }

    @DeleteMapping("/{id}/like/{userId}")
    public Film deleteLikeOnFilm(@PathVariable int id, @PathVariable int userId) {
        log.debug("Удаление лайка у фильма id={} от пользователя userId={}", id, userId);
        return filmService.deleteLike(id, userId);
    }
}
