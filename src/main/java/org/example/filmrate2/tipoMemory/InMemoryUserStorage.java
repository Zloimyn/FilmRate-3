package org.example.filmrate2.tipoMemory;

import org.example.filmrate2.exceptions.NotFoundException;
import org.example.filmrate2.interfaces.UserStorage;
import org.example.filmrate2.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class InMemoryUserStorage implements UserStorage {
    private static final Logger log = LoggerFactory.getLogger(InMemoryUserStorage.class);
    private final Map<Integer, User> userHashMap = new HashMap<>();
    private int idCounter = 1;

    @Override
    public List<User> findAll() {
        return new ArrayList<>(userHashMap.values());
    }

    @Override
    public User addUser(User user) {
        user.setId(idCounter++);
        userHashMap.put(user.getId(), user);
        log.debug("Пользователь добавлен в память с id={}", user.getId());
        return user;
    }

    @Override
    public User updateUser(User user) {
        User existing = userHashMap.get(user.getId());
        if (existing == null) {
            throw new NotFoundException("Пользователь с id=" + user.getId() + " не найден");
        }
        user.setFriends(new HashSet<>(existing.getFriends()));
        userHashMap.put(user.getId(), user);
        log.debug("Пользователь с id={} обновлен в памяти", user.getId());
        return user;
    }

    @Override
    public void deleteUser(int id) {
        User removed = userHashMap.remove(id);
        if (removed == null) {
            throw new NotFoundException("Пользователь с id=" + id + " не найден");
        }
        for (User other : userHashMap.values()) {
            other.getFriends().remove((long) id);
        }
        log.debug("Пользователь с id={} удален из памяти", id);
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(userHashMap.get(id));
    }

    @Override
    public void addFriend(int userId, int friendId) {
        User user = getRequiredUser(userId);
        getRequiredUser(friendId);
        user.getFriends().add((long) friendId);
    }

    @Override
    public void deleteFriend(int userId, int friendId) {
        User user = getRequiredUser(userId);
        getRequiredUser(friendId);
        user.getFriends().remove((long) friendId);
    }

    @Override
    public List<User> getFriends(int userId) {
        User user = getRequiredUser(userId);
        return user.getFriends().stream()
                .map(id -> userHashMap.get(id.intValue()))
                .filter(u -> u != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getCommonFriends(int userId, int otherId) {
        User user = getRequiredUser(userId);
        User other = getRequiredUser(otherId);
        Set<Long> otherFriends = other.getFriends();
        return user.getFriends().stream()
                .filter(otherFriends::contains)
                .map(id -> userHashMap.get(id.intValue()))
                .filter(u -> u != null)
                .collect(Collectors.toList());
    }

    private User getRequiredUser(int id) {
        User user = userHashMap.get(id);
        if (user == null) {
            throw new NotFoundException("Пользователь с id=" + id + " не найден");
        }
        return user;
    }
}
