package ru.yandex.practicum.filmorate.storage.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Long, User> users = new HashMap<>();

    @Override
    public User getUser(Long id) {
        log.debug("Get user by id: {}", id);
        if (id == null) {
            log.warn("id is null");
            throw new ConditionsNotMetException("Id должен быть указан");
        }
        if (users.containsKey(id)) {
            log.debug("User exists");
            return users.get(id);
        }
        log.warn("User's id wasn't found");
        throw new NotFoundException("Пользователь с id = " + id + " не найден");
    }

    @Override
    public Collection<User> getUsers() {
        log.debug("Find all users, in total: {}", users.size());
        return users.values();
    }

    @Override
    public User addUser(User user) {
        log.debug("Add new user: {}", user);
        if (user.getName() == null || user.getName().isBlank()) {
            log.debug("Login is the name");
            user.setName(user.getLogin());
        }
        user.setId(getNextId());
        users.put(user.getId(), user);
        log.info("Created user: {}", user);
        return user;
    }

    @Override
    public User updateUser(User newUser) {
        log.debug("Update user: {}", newUser);
        User oldUser = getUser(newUser.getId());
        oldUser.setEmail(newUser.getEmail());
        oldUser.setLogin(newUser.getLogin());
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            log.debug("Login is the name");
            oldUser.setName(oldUser.getLogin());
        } else {
            oldUser.setName(newUser.getName());
        }
        oldUser.setBirthday(newUser.getBirthday());
        log.info("Updated user: {}", oldUser);
        return oldUser;
    }

    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0L);
        return ++currentMaxId;
    }

    @Override
    public void deleteUser(Long id) {
        log.debug("Delete user by id: {}", id);
        getUser(id);
        users.remove(id);
        log.info("Deleted user with id: {}", id);
    }
}
