package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilmService {
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    public Collection<Film> getFilms() {
        return filmStorage.getFilms();
    }

    public Film getFilm(Long id) {
        return filmStorage.getFilm(id);
    }

    public Film addFilm(Film film) {
        return filmStorage.addFilm(film);
    }

    public Film updateFilm(Film film) {
        return filmStorage.updateFilm(film);
    }

    public void addLike(Long id, Long userId) {
        log.debug("Adding like to Film {} by User {}", id, userId);
        User user = userStorage.getUser(userId);
        Film film = filmStorage.getFilm(id);
        film.addFan(userId);
        user.addFavoriteFilm(id);
        log.debug("Added like to Film {} by User {}", id, userId);
    }

    public void deleteLike(Long id, Long userId) {
        log.debug("Removing like to Film {} by User {}", id, userId);
        User user = userStorage.getUser(userId);
        Film film = filmStorage.getFilm(id);
        film.deleteFan(userId);
        user.deleteFavoriteFilm(id);
        log.debug("Removed like to Film {} by User {}", id, userId);
    }

    public List<Film> getPopularFilms(int count) {
        log.debug("Getting Top Films from DB");

        if (count <= 0) {
            throw new ConditionsNotMetException("count должен быть положительным");
        }

        return filmStorage.getFilms().stream()
                .sorted(Comparator.comparingInt(
                        (Film film) -> film.getFans().size()).reversed())
                .limit(count)
                .toList();
    }
}
