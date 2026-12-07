package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserStorage userStorage;

    public Collection<User> getUsers() {
        return userStorage.getUsers();
    }

    public User getUser(Long id) {
        return userStorage.getUser(id);
    }

    public User addUser(User user) {
        return userStorage.addUser(user);
    }

    public User updateUser(User user) {
        return userStorage.updateUser(user);
    }

    public List<User> getFriends(Long id) {
        log.debug("Get friends by id {}", id);
        User user = userStorage.getUser(id);
        log.debug("Return friends by id {}", id);
        return user.getFriends().stream()
                .map(userStorage::getUser)
                .toList();
    }

    public void addFriend(Long id, Long friendId) {
        log.debug("Adding friend with id {}", friendId);
        if (Objects.equals(id, friendId)) {
            log.warn("User's id wasn't found");
            throw new ConditionsNotMetException("Нельзя добавить самого себя в друзья");
        }
        User user = userStorage.getUser(id);
        User friend = userStorage.getUser(friendId);
        user.addFriend(friendId);
        friend.addFriend(id);
        log.debug("User {} and user {} are friends now", id, friendId);
    }

    public void deleteFriend(Long id, Long friendId) {
        log.debug("Delete friend with id {}", friendId);
        User user = userStorage.getUser(id);
        User friend = userStorage.getUser(friendId);
        user.deleteFriend(friendId);
        friend.deleteFriend(id);
        log.debug("User {} and user {} aren't friends anymore", id, friendId);
    }

    public List<User> getCommonFriends(Long id, Long otherId) {
        log.debug("Get common friends by ids {}, {}", id, otherId);
        User user = userStorage.getUser(id);
        User otherUser = userStorage.getUser(otherId);
        log.debug("Return common friends by ids {}, {}", id, otherUser.getId());
        return user.getFriends().stream()
                .filter(otherUser.getFriends()::contains)
                .map(userStorage::getUser)
                .toList();
    }
}
