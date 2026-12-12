package org.example.filmrate2.interfaces;

import org.example.filmrate2.models.Film;

import java.util.List;
import java.util.Optional;

public interface FilmStorage {
    Film addFilm(Film film);
    Film updateFilm(Film film);
    void deleteFilm(int id);
    List<Film> findAll();
    Optional<Film> findById(int id);
    void addLike(int filmId, int userId);
    void deleteLike(int filmId, int userId);

    void removeLikesByUser(int userId);

    List<Film> getPopular(int count);
}
