package org.example.filmrate2.interfaces;

import org.example.filmrate2.models.Genre;

import java.util.List;
import java.util.Optional;

public interface GenreStorage {
    List<Genre> findAll();

    Optional<Genre> findById(int id);
}
