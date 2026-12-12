package org.example.filmrate2.controller;

import org.example.filmrate2.models.User;
import org.example.filmrate2.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> allUsers() {
        log.debug("Запрос списка всех пользователей");
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public User findUser(@PathVariable int id) {
        log.debug("Запрос пользователя с id={}", id);
        return userService.findById(id);
    }

    @GetMapping("/{id}/friends")
    public List<User> findAllFriendsForUser(@PathVariable int id) {
        log.debug("Запрос друзей пользователя с id={}", id);
        return userService.getFriends(id);
    }

    @GetMapping("/{id}/friends/common/{otherId}")
    public List<User> findCommonFriends(@PathVariable int id, @PathVariable int otherId) {
        log.debug("Запрос общих друзей пользователей id={} и otherId={}", id, otherId);
        return userService.getCommonFriends(id, otherId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody User user) {
        log.debug("Создание пользователя: {}", user != null ? user.getLogin() : null);
        return userService.addUser(user);
    }

    @PutMapping
    public User updateUser(@RequestBody User user) {
        log.debug("Обновление пользователя с id={}", user != null ? user.getId() : null);
        return userService.updateUser(user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        log.debug("Удаление пользователя с id={}", id);
        userService.deleteUser(id);
    }

    @PutMapping("/{id}/friends/{friendId}")
    public User addFriendToUser(@PathVariable int id, @PathVariable int friendId) {
        log.debug("Добавление в друзья: userId={}, friendId={}", id, friendId);
        return userService.addFriend(id, friendId);
    }

    @DeleteMapping("/{id}/friends/{friendId}")
    public void deleteFriendUser(@PathVariable int id, @PathVariable int friendId) {
        log.debug("Удаление из друзей: userId={}, friendId={}", id, friendId);
        userService.deleteFriend(id, friendId);
    }
}
