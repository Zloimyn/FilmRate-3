package org.example.filmrate2.models;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode
public class User {
    private Set<Long> friends = new HashSet<>();
    private int id;
    private String email;
    private String login;
    private String name;
    private LocalDate birthday;
}
