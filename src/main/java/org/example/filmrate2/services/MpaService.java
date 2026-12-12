package org.example.filmrate2.services;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.interfaces.MpaStorage;
import org.example.filmrate2.models.Mpa;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MpaService {
    private final MpaStorage mpaStorage;

    public MpaService(MpaStorage mpaStorage) {
        this.mpaStorage = mpaStorage;
    }

    public List<Mpa> findAll() {
        return mpaStorage.findAll();
    }

    public Mpa findById(int id) {
        return mpaStorage.findById(id)
                .orElseThrow(() -> new NotFoundException("Рейтинг MPA с id=" + id + " не найден"));
    }
}
