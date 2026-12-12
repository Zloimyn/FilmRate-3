package org.example.filmrate2.tipoMemory;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.interfaces.FilmStorage;
import org.example.filmrate2.models.Film;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class InMemoryFilmStorage implements FilmStorage {
    private static final Logger log = LoggerFactory.getLogger(InMemoryFilmStorage.class);
    private final Map<Integer, Film> filmHashMap = new HashMap<>();
    private int idCounter = 1;

    @Override
    public List<Film> findAll() {
        return new ArrayList<>(filmHashMap.values());
    }

    @Override
    public Film addFilm(Film film) {
        film.setId(idCounter++);
        filmHashMap.put(film.getId(), film);
        log.debug("Фильм добавлен в память с id={}", film.getId());
        return film;
    }

    @Override
    public Film updateFilm(Film film) {
        Film existing = filmHashMap.get(film.getId());
        if (existing == null) {
            throw new NotFoundException("Фильм с id=" + film.getId() + " не найден");
        }
        film.setLikes(new HashSet<>(existing.getLikes()));
        filmHashMap.put(film.getId(), film);
        log.debug("Фильм с id={} обновлен в памяти", film.getId());
        return film;
    }

    @Override
    public void deleteFilm(int id) {
        if (filmHashMap.remove(id) == null) {
            throw new NotFoundException("Фильм с id=" + id + " не найден");
        }
        log.debug("Фильм с id={} удален из памяти", id);
    }

    @Override
    public Optional<Film> findById(int id) {
        return Optional.ofNullable(filmHashMap.get(id));
    }

    @Override
    public void addLike(int filmId, int userId) {
        Film film = filmHashMap.get(filmId);
        if (film == null) {
            throw new NotFoundException("Фильм с id=" + filmId + " не найден");
        }
        film.getLikes().add((long) userId);
    }

    @Override
    public void deleteLike(int filmId, int userId) {
        Film film = filmHashMap.get(filmId);
        if (film == null) {
            throw new NotFoundException("Фильм с id=" + filmId + " не найден");
        }
        film.getLikes().remove((long) userId);
    }

    @Override
    public void removeLikesByUser(int userId) {
        for (Film film : filmHashMap.values()) {
            film.getLikes().remove((long) userId);
        }
    }

    @Override
    public List<Film> getPopular(int count) {
        return filmHashMap.values().stream()
                .sorted((f1, f2) -> Integer.compare(f2.getLikes().size(), f1.getLikes().size()))
                .limit(count)
                .collect(Collectors.toList());
    }
}
