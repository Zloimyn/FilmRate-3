package org.example.filmrate2.services;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.exceptions.ValidationException;
import org.example.filmrate2.interfaces.FilmStorage;
import org.example.filmrate2.interfaces.UserStorage;
import org.example.filmrate2.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+$");

    private final UserStorage userStorage;
    private final FilmStorage filmStorage;

    public UserService(
            @Qualifier("userDbStorage") UserStorage userStorage,
            @Qualifier("filmDbStorage") FilmStorage filmStorage) {
        this.userStorage = userStorage;
        this.filmStorage = filmStorage;
    }

    public User addUser(User user) {
        validateAndNormalizeUser(user);
        ensureUniqueEmailAndLogin(user, false);
        User created = userStorage.addUser(user);
        log.info("Создан пользователь id={}, login={}", created.getId(), created.getLogin());
        return created;
    }

    public User updateUser(User user) {
        validateAndNormalizeUser(user);
        ensureUniqueEmailAndLogin(user, true);
        User updated = userStorage.updateUser(user);
        log.info("Обновлен пользователь id={}, login={}", updated.getId(), updated.getLogin());
        return updated;
    }

    public void deleteUser(int id) {
        userStorage.deleteUser(id);
        filmStorage.removeLikesByUser(id);
        log.info("Удален пользователь id={} и его лайки", id);
    }

    public List<User> findAll() {
        return userStorage.findAll();
    }

    public User findById(int id) {
        return userStorage.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + id + " не найден"));
    }

    public User addFriend(int userId, int friendId) {
        if (userId == friendId) {
            throw new ValidationException("Нельзя добавить себя в друзья");
        }
        findById(userId);
        findById(friendId);
        userStorage.addFriend(userId, friendId);
        log.info("Пользователи id={} и id={} стали друзьями", userId, friendId);
        return findById(userId);
    }

    public void deleteFriend(int userId, int friendId) {
        if (userId == friendId) {
            throw new ValidationException("Нельзя удалить себя из друзей");
        }
        findById(userId);
        findById(friendId);
        userStorage.deleteFriend(userId, friendId);
        log.info("Пользователи id={} и id={} удалены из друзей", userId, friendId);
    }

    public List<User> getFriends(int userId) {
        findById(userId);
        return userStorage.getFriends(userId);
    }

    public List<User> getCommonFriends(int userId, int otherId) {
        findById(userId);
        findById(otherId);
        return userStorage.getCommonFriends(userId, otherId);
    }

    private void ensureUniqueEmailAndLogin(User user, boolean isUpdate) {
        for (User existing : userStorage.findAll()) {
            if (isUpdate && existing.getId() == user.getId()) {
                continue;
            }
            if (existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new ValidationException("Пользователь с таким email уже существует: " + user.getEmail());
            }
            if (existing.getLogin().equalsIgnoreCase(user.getLogin())) {
                throw new ValidationException("Пользователь с таким логином уже существует: " + user.getLogin());
            }
        }
    }

    private void validateAndNormalizeUser(User user) {
        if (user == null) {
            throw new ValidationException("Данные пользователя не могут быть пустыми");
        }
        if (user.getEmail() == null || !EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new ValidationException("Электронная почта должна содержать текст до и после символа @ и не содержать пробелов");
        }
        if (user.getLogin() == null || user.getLogin().isBlank() || user.getLogin().contains(" ")) {
            throw new ValidationException("Логин не может быть пустым и содержать пробелы");
        }
        if (user.getBirthday() == null) {
            throw new ValidationException("Дата рождения не может быть пустой");
        }
        if (user.getBirthday().getYear() <= 0) {
            throw new ValidationException("Год рождения должен быть положительным");
        }
        if (user.getBirthday().isAfter(LocalDate.now())) {
            throw new ValidationException("Дата рождения не может быть в будущем");
        }
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
    }
}
