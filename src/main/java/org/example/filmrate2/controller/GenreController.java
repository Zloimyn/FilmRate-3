package org.example.filmrate2.controller;

import org.example.filmrate2.models.Genre;
import org.example.filmrate2.services.GenreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/genres")
public class GenreController {
    private static final Logger log = LoggerFactory.getLogger(GenreController.class);
    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public List<Genre> allGenres() {
        log.debug("Запрос списка всех жанров");
        return genreService.findAll();
    }

    @GetMapping("/{id}")
    public Genre findGenre(@PathVariable int id) {
        log.debug("Запрос жанра с id={}", id);
        return genreService.findById(id);
    }
}
