package org.example.filmrate2.models;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode
public class Film {
    private Set<Long> likes = new HashSet<>();
    private Set<Genre> genres = new LinkedHashSet<>();
    private Mpa mpa;
    private int id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private int duration;
}
