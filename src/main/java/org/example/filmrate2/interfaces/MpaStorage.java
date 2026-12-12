package org.example.filmrate2.interfaces;

import org.example.filmrate2.models.Mpa;

import java.util.List;
import java.util.Optional;

public interface MpaStorage {
    List<Mpa> findAll();

    Optional<Mpa> findById(int id);
}
