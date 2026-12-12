package org.example.filmrate2.interfaces;

import org.example.filmrate2.models.User;

import java.util.List;
import java.util.Optional;

public interface UserStorage {
    User addUser(User user);
    User updateUser(User user);
    void deleteUser(int id);
    List<User> findAll();
    Optional<User> findById(int id);
    void addFriend(int userId, int friendId);
    void deleteFriend(int userId, int friendId);
    List<User> getFriends(int userId);
    List<User> getCommonFriends(int userId, int otherId);
}
