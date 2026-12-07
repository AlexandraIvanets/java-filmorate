package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.FilmService;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.film.InMemoryFilmStorage;
import ru.yandex.practicum.filmorate.storage.user.InMemoryUserStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

class FilmControllerTest {
    private static final LocalDate FIRST_FILM_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private FilmController filmController;
    private UserStorage userStorage;

    @BeforeEach
    public void setup() {
        FilmStorage filmStorage = new InMemoryFilmStorage();
        userStorage = new InMemoryUserStorage();
        FilmService filmService = new FilmService(filmStorage, userStorage);

        filmController = new FilmController(filmService);
    }

    private User createUser() {
        User user = new User();
        user.setEmail("mail@mail.ru");
        user.setLogin("login");
        user.setBirthday(LocalDate.of(1990, 1, 1));
        return userStorage.addUser(user);
    }

    private Film createFilm() {
        return filmController.create(createValidFilm());
    }

    private Film createValidFilm() {
        Film film = new Film();
        film.setName("Film name");
        film.setDescription("Film description");
        film.setReleaseDate(LocalDate.of(2000, 1, 1));
        film.setDuration(120);
        return film;
    }

    @Test
    public void findAllReturnsEmptyListInitially() {
        Assertions.assertTrue(filmController.findAll().isEmpty());
    }

    @Test
    public void createAssignsSequentialIds() {
        Film film1 = createFilm();
        Film film2 = createFilm();

        Assertions.assertEquals(1L, film1.getId());
        Assertions.assertEquals(2L, film2.getId());
        Assertions.assertEquals(2, filmController.findAll().size());
    }

    @Test
    public void createFilmWithFirstFilmReleaseDate() {
        Film film = createValidFilm();
        film.setReleaseDate(FIRST_FILM_RELEASE_DATE);

        Film created = filmController.create(film);

        Assertions.assertEquals(FIRST_FILM_RELEASE_DATE, created.getReleaseDate());
        Assertions.assertEquals(1, filmController.findAll().size());
    }

    @Test
    public void createFilmWithReleaseDateDayAfterFirstFilm() {
        Film film = createValidFilm();
        film.setReleaseDate(FIRST_FILM_RELEASE_DATE.plusDays(1));

        filmController.create(film);

        Assertions.assertEquals(1, filmController.findAll().size());
    }

    @Test
    public void updateChangesAllFields() {
        Film saved = createFilm();

        Film update = new Film();
        update.setId(saved.getId());
        update.setName("Updated name");
        update.setDescription("Updated description");
        update.setReleaseDate(LocalDate.of(1989, 4, 17));
        update.setDuration(190);

        Film updated = filmController.update(update);

        Assertions.assertEquals(saved.getId(), updated.getId());
        Assertions.assertEquals("Updated name", updated.getName());
        Assertions.assertEquals("Updated description", updated.getDescription());
        Assertions.assertEquals(LocalDate.of(1989, 4, 17), updated.getReleaseDate());
        Assertions.assertEquals(190, updated.getDuration());
        Assertions.assertEquals(1, filmController.findAll().size(), "Обновление не должно добавлять новый фильм");
    }

    @Test
    public void updateFilmWithFirstFilmReleaseDate() {
        Film saved = createFilm();

        Film update = createValidFilm();
        update.setId(saved.getId());
        update.setReleaseDate(FIRST_FILM_RELEASE_DATE);

        Film updated = filmController.update(update);

        Assertions.assertEquals(FIRST_FILM_RELEASE_DATE, updated.getReleaseDate());
    }

    @Test
    public void updateUnknownFilmThrowsNotFound() {
        createFilm();

        Film update = createValidFilm();
        update.setId(999L);

        Assertions.assertThrows(NotFoundException.class, () -> filmController.update(update));
    }

    @Test
    public void updateEmptyFilmIsRejected() {
        ConditionsNotMetException exception = Assertions.assertThrows(ConditionsNotMetException.class,
                () -> filmController.update(new Film()));

        Assertions.assertEquals("Id должен быть указан", exception.getMessage());
    }

    @Test
    public void likeFilmAddsUserToFans() {
        Film film = createFilm();
        User user = createUser();

        filmController.likeFilm(film.getId(), user.getId());

        Assertions.assertEquals(Set.of(user.getId()), film.getFans());
        Assertions.assertTrue(userStorage.getUser(user.getId()).getFavoriteFilms().contains(film.getId()));
    }

    @Test
    public void sameUserCanLikeOnlyOnce() {
        Film film = createFilm();
        User user = createUser();

        filmController.likeFilm(film.getId(), user.getId());
        filmController.likeFilm(film.getId(), user.getId());

        Assertions.assertEquals(1, film.getFans().size());
    }

    @Test
    public void differentUsersLikesAreCounted() {
        Film film = createFilm();
        User user1 = createUser();
        User user2 = createUser();

        filmController.likeFilm(film.getId(), user1.getId());
        filmController.likeFilm(film.getId(), user2.getId());

        Assertions.assertEquals(2, film.getFans().size());
    }

    @Test
    public void likeWithUnknownFilmOrUserThrowsNotFound() {
        Film film = createFilm();
        User user = createUser();

        Assertions.assertThrows(NotFoundException.class, () -> filmController.likeFilm(999L, user.getId()));
        Assertions.assertThrows(NotFoundException.class, () -> filmController.likeFilm(film.getId(), 999L));
        Assertions.assertTrue(film.getFans().isEmpty());
    }

    @Test
    public void deleteLikeRemovesUserFromFans() {
        Film film = createFilm();
        User user = createUser();
        filmController.likeFilm(film.getId(), user.getId());

        filmController.deleteLike(film.getId(), user.getId());

        Assertions.assertTrue(film.getFans().isEmpty());
        Assertions.assertFalse(userStorage.getUser(user.getId()).getFavoriteFilms().contains(film.getId()));
    }

    @Test
    public void deleteNotExistingLikeDoesNothing() {
        Film film = createFilm();
        User user = createUser();

        Assertions.assertDoesNotThrow(() -> filmController.deleteLike(film.getId(), user.getId()));
        Assertions.assertTrue(film.getFans().isEmpty());
    }

    @Test
    public void deleteLikeWithUnknownFilmOrUserThrowsNotFound() {
        Film film = createFilm();
        User user = createUser();
        filmController.likeFilm(film.getId(), user.getId());

        Assertions.assertThrows(NotFoundException.class, () -> filmController.deleteLike(999L, user.getId()));
        Assertions.assertThrows(NotFoundException.class, () -> filmController.deleteLike(film.getId(), 999L));
        Assertions.assertEquals(1, film.getFans().size());
    }

    @Test
    public void popularFilmsAreSortedByLikesDescending() {
        Film film1 = createFilm();
        Film film2 = createFilm();
        Film film3 = createFilm();
        User user1 = createUser();
        User user2 = createUser();
        User user3 = createUser();

        filmController.likeFilm(film2.getId(), user1.getId());
        filmController.likeFilm(film2.getId(), user2.getId());
        filmController.likeFilm(film2.getId(), user3.getId());
        filmController.likeFilm(film3.getId(), user1.getId());
        filmController.likeFilm(film3.getId(), user2.getId());
        filmController.likeFilm(film1.getId(), user1.getId());

        List<Long> ids = filmController.getPopularFilms(10).stream()
                .map(Film::getId)
                .toList();

        Assertions.assertEquals(List.of(film2.getId(), film3.getId(), film1.getId()), ids);
    }

    @Test
    public void popularFilmsRespectsCount() {
        for (int i = 0; i < 12; i++) {
            createFilm();
        }

        Assertions.assertEquals(10, filmController.getPopularFilms(10).size());
        Assertions.assertEquals(3, filmController.getPopularFilms(3).size());
    }

    @Test
    public void popularFilmsReturnsAllWhenCountExceedsTotal() {
        createFilm();
        createFilm();

        Assertions.assertEquals(2, filmController.getPopularFilms(1000).size());
    }

    @Test
    public void popularFilmsIsEmptyWhenNoFilms() {
        Assertions.assertTrue(filmController.getPopularFilms(10).isEmpty());
    }

    @Test
    public void popularFilmsReflectsDeletedLike() {
        Film film1 = createFilm();
        Film film2 = createFilm();
        User user = createUser();
        filmController.likeFilm(film1.getId(), user.getId());
        filmController.likeFilm(film2.getId(), user.getId());
        User user2 = createUser();
        filmController.likeFilm(film1.getId(), user2.getId());

        filmController.deleteLike(film1.getId(), user.getId());
        filmController.deleteLike(film1.getId(), user2.getId());

        Collection<Film> popular = filmController.getPopularFilms(1);
        Assertions.assertEquals(film2.getId(), popular.iterator().next().getId());
    }
}