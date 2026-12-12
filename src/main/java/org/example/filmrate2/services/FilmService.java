package org.example.filmrate2.services;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.exceptions.ValidationException;
import org.example.filmrate2.interfaces.FilmStorage;
import org.example.filmrate2.interfaces.GenreStorage;
import org.example.filmrate2.interfaces.MpaStorage;
import org.example.filmrate2.interfaces.UserStorage;
import org.example.filmrate2.models.Film;
import org.example.filmrate2.models.Genre;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FilmService {
    private static final Logger log = LoggerFactory.getLogger(FilmService.class);
    private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;
    private final MpaStorage mpaStorage;
    private final GenreStorage genreStorage;

    public FilmService(
            @Qualifier("filmDbStorage") FilmStorage filmStorage,
            @Qualifier("userDbStorage") UserStorage userStorage,
            MpaStorage mpaStorage,
            GenreStorage genreStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
        this.mpaStorage = mpaStorage;
        this.genreStorage = genreStorage;
    }

    public Film addFilm(Film film) {
        validateFilm(film);
        Film created = filmStorage.addFilm(film);
        log.info("Добавлен фильм id={}, name={}", created.getId(), created.getName());
        return created;
    }

    public Film updateFilm(Film film) {
        validateFilm(film);
        Film updated = filmStorage.updateFilm(film);
        log.info("Обновлен фильм id={}, name={}", updated.getId(), updated.getName());
        return updated;
    }

    public void deleteFilm(int id) {
        filmStorage.deleteFilm(id);
        log.info("Удален фильм id={}", id);
    }

    public List<Film> findAll() {
        return filmStorage.findAll();
    }

    public Film findById(int id) {
        return filmStorage.findById(id)
                .orElseThrow(() -> new NotFoundException("Фильм с id=" + id + " не найден"));
    }

    public Film addLike(int filmId, int userId) {
        findById(filmId);
        ensureUserExists(userId);
        filmStorage.addLike(filmId, userId);
        log.info("Пользователь id={} поставил лайк фильму id={}", userId, filmId);
        return findById(filmId);
    }

    public Film deleteLike(int filmId, int userId) {
        findById(filmId);
        ensureUserExists(userId);
        filmStorage.deleteLike(filmId, userId);
        log.info("Пользователь id={} удалил лайк у фильма id={}", userId, filmId);
        return findById(filmId);
    }

    public List<Film> getPopular(int count) {
        if (count <= 0) {
            throw new ValidationException("Параметр count должен быть больше 0");
        }
        return filmStorage.getPopular(count);
    }

    private void ensureUserExists(int userId) {
        userStorage.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));
    }

    private void validateFilm(Film film) {
        if (film == null) {
            throw new ValidationException("Данные фильма не могут быть пустыми");
        }
        if (film.getName() == null || film.getName().isBlank()) {
            throw new ValidationException("Название фильма не может быть пустым");
        }
        if (film.getDescription() != null && film.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException("Максимальная длина описания — " + MAX_DESCRIPTION_LENGTH + " символов");
        }
        if (film.getReleaseDate() == null || film.getReleaseDate().isBefore(MIN_RELEASE_DATE)) {
            throw new ValidationException("Дата релиза не может быть раньше " + MIN_RELEASE_DATE);
        }
        if (film.getDuration() <= 0) {
            throw new ValidationException("Продолжительность фильма должна быть положительной");
        }
        if (film.getMpa() != null) {
            Integer mpaId = film.getMpa().getId();
            if (mpaId == null) {
                throw new ValidationException("Идентификатор рейтинга MPA не может быть пустым");
            }
            mpaStorage.findById(mpaId)
                    .orElseThrow(() -> new NotFoundException("Рейтинг MPA с id=" + mpaId + " не найден"));
        }
        if (film.getGenres() != null) {
            for (Genre genre : film.getGenres()) {
                if (genre.getId() == null) {
                    throw new ValidationException("Идентификатор жанра не может быть пустым");
                }
                genreStorage.findById(genre.getId())
                        .orElseThrow(() -> new NotFoundException("Жанр с id=" + genre.getId() + " не найден"));
            }
        }
    }
}
