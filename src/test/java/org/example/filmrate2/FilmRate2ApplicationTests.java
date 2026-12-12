package org.example.filmrate2;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.exceptions.ValidationException;
import org.example.filmrate2.models.Film;
import org.example.filmrate2.models.Genre;
import org.example.filmrate2.models.Mpa;
import org.example.filmrate2.models.User;
import org.example.filmrate2.services.FilmService;
import org.example.filmrate2.services.GenreService;
import org.example.filmrate2.services.MpaService;
import org.example.filmrate2.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class FilmRate2ApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private FilmService filmService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private MpaService mpaService;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void contextLoadsAndSeedDataExists() {
        assertNotNull(userService);
        assertNotNull(filmService);
        assertEquals(6, genreService.findAll().size());
        assertEquals(5, mpaService.findAll().size());
        assertEquals("Комедия", genreService.findById(1).getName());
        assertEquals("G", mpaService.findById(1).getName());
    }

    @Test
    void userValidationAndUniqueness() {
        User noAt = new User();
        noAt.setEmail("invalid-email");
        noAt.setLogin("user_no_at");
        noAt.setBirthday(LocalDate.of(2000, 1, 1));
        assertThrows(ValidationException.class, () -> userService.addUser(noAt));

        User nothingBeforeAt = new User();
        nothingBeforeAt.setEmail("@mail.ru");
        nothingBeforeAt.setLogin("user_before");
        nothingBeforeAt.setBirthday(LocalDate.of(2000, 1, 1));
        assertThrows(ValidationException.class, () -> userService.addUser(nothingBeforeAt));

        User zeroYearBirthday = new User();
        zeroYearBirthday.setEmail("zero@mail.ru");
        zeroYearBirthday.setLogin("zero_year");
        zeroYearBirthday.setBirthday(LocalDate.of(0, 1, 1));
        assertThrows(ValidationException.class, () -> userService.addUser(zeroYearBirthday));

        User futureBirthday = new User();
        futureBirthday.setEmail("future@mail.ru");
        futureBirthday.setLogin("future_user");
        futureBirthday.setBirthday(LocalDate.now().plusDays(1));
        assertThrows(ValidationException.class, () -> userService.addUser(futureBirthday));

        User blankName = new User();
        blankName.setEmail("u1@mail.ru");
        blankName.setLogin("user1");
        blankName.setName("   ");
        blankName.setBirthday(LocalDate.of(2000, 5, 10));

        User created = userService.addUser(blankName);
        assertTrue(created.getId() > 0);
        assertEquals("user1", created.getName());

        User duplicateEmail = new User();
        duplicateEmail.setEmail("U1@mail.ru");
        duplicateEmail.setLogin("another_login");
        duplicateEmail.setBirthday(LocalDate.of(2000, 1, 1));
        assertThrows(ValidationException.class, () -> userService.addUser(duplicateEmail));

        User second = createValidUser("u2@mail.ru", "user2");
        User conflictUpdate = new User();
        conflictUpdate.setId(second.getId());
        conflictUpdate.setEmail("u1@mail.ru");
        conflictUpdate.setLogin("user2");
        conflictUpdate.setBirthday(LocalDate.of(1998, 2, 2));
        assertThrows(ValidationException.class, () -> userService.updateUser(conflictUpdate));

        assertThrows(NotFoundException.class, () -> userService.findById(99999));
    }

    @Test
    void oneWayFriendsAndCommonFriends() {
        User u1 = createValidUser("a@mail.ru", "alpha");
        User u2 = createValidUser("b@mail.ru", "beta");
        User u3 = createValidUser("c@mail.ru", "gamma");

        userService.addFriend(u1.getId(), u2.getId());
        userService.addFriend(u3.getId(), u2.getId());

        assertThrows(ValidationException.class, () -> userService.addFriend(u1.getId(), u1.getId()));

        List<User> u1Friends = userService.getFriends(u1.getId());
        List<User> u2Friends = userService.getFriends(u2.getId());
        assertEquals(1, u1Friends.size());
        assertEquals(u2.getId(), u1Friends.get(0).getId());
        assertTrue(u2Friends.isEmpty());

        User updatedU1 = new User();
        updatedU1.setId(u1.getId());
        updatedU1.setEmail("a@mail.ru");
        updatedU1.setLogin("alpha");
        updatedU1.setName("Alpha Updated");
        updatedU1.setBirthday(LocalDate.of(1998, 3, 15));
        userService.updateUser(updatedU1);
        assertEquals(1, userService.getFriends(u1.getId()).size());

        List<User> common = userService.getCommonFriends(u1.getId(), u3.getId());
        assertEquals(1, common.size());
        assertEquals(u2.getId(), common.get(0).getId());

        userService.deleteFriend(u1.getId(), u2.getId());
        assertTrue(userService.getFriends(u1.getId()).isEmpty());
    }

    @Test
    void filmWithMpaGenresLikesAndDeleteUser() {
        Film f1 = createValidFilm("Film One", 2001, 120, 1, List.of(1, 2));
        Film f2 = createValidFilm("Film Two", 2005, 90, 3, List.of(4));

        assertEquals("G", f1.getMpa().getName());
        assertEquals(2, f1.getGenres().size());

        User u1 = createValidUser("d@mail.ru", "delta");
        User u2 = createValidUser("e@mail.ru", "epsilon");

        filmService.addLike(f2.getId(), u1.getId());
        filmService.addLike(f2.getId(), u2.getId());
        filmService.addLike(f1.getId(), u1.getId());

        Film updatedF2 = new Film();
        updatedF2.setId(f2.getId());
        updatedF2.setName("Film Two Updated");
        updatedF2.setDescription("Новое описание");
        updatedF2.setReleaseDate(LocalDate.of(2005, 5, 1));
        updatedF2.setDuration(95);
        updatedF2.setMpa(new Mpa(4, null));
        updatedF2.setGenres(Set.of(new Genre(2, null)));
        Film savedF2 = filmService.updateFilm(updatedF2);

        assertEquals(2, savedF2.getLikes().size());
        assertEquals("R", savedF2.getMpa().getName());
        assertEquals(1, savedF2.getGenres().size());

        userService.deleteUser(u1.getId());
        assertFalse(filmService.findById(f2.getId()).getLikes().contains((long) u1.getId()));
        assertEquals(1, filmService.findById(f2.getId()).getLikes().size());
        assertTrue(filmService.findById(f1.getId()).getLikes().isEmpty());
    }

    @Test
    void httpEndpointsReturnExpectedStatuses() throws Exception {
        mockMvc.perform(get("/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6));

        mockMvc.perform(get("/genres/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Комедия"));

        mockMvc.perform(get("/genres/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/mpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));

        mockMvc.perform(get("/mpa/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("G"));

        mockMvc.perform(get("/mpa/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"http@mail.ru\",\"login\":\"http_user\",\"name\":\"Http User\",\"birthday\":\"1999-04-12\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.login").value("http_user"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bad\",\"login\":\"bad_user\",\"birthday\":\"1999-04-12\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(get("/users/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"HTTP Film\",\"description\":\"Desc\",\"releaseDate\":\"2020-01-15\",\"duration\":110,\"mpa\":{\"id\":2},\"genres\":[{\"id\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("HTTP Film"))
                .andExpect(jsonPath("$.mpa.name").value("PG"))
                .andExpect(jsonPath("$.genres[0].name").value("Комедия"));

        mockMvc.perform(get("/films/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    private User createValidUser(String email, String login) {
        User u = new User();
        u.setEmail(email);
        u.setLogin(login);
        u.setName(login);
        u.setBirthday(LocalDate.of(1998, 1, 1));
        return userService.addUser(u);
    }

    private Film createValidFilm(String name, int releaseYear, int duration, int mpaId, List<Integer> genreIds) {
        Film f = new Film();
        f.setName(name);
        f.setDescription("Описание фильма");
        f.setReleaseDate(LocalDate.of(releaseYear, 1, 1));
        f.setDuration(duration);
        f.setMpa(new Mpa(mpaId, null));
        Set<Genre> genres = new LinkedHashSet<>();
        for (Integer genreId : genreIds) {
            genres.add(new Genre(genreId, null));
        }
        f.setGenres(genres);
        return filmService.addFilm(f);
    }
}
