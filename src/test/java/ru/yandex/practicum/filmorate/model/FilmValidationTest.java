package ru.yandex.practicum.filmorate.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

class FilmValidationTest {
    private static ValidatorFactory factory;
    private static Validator validator;
    private static final LocalDate FIRST_FILM_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    @BeforeAll
    public static void setupValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    public static void closeValidator() {
        factory.close();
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
    public void validFilmHasNoViolations() {
        Set<ConstraintViolation<Film>> violations = validator.validate(createValidFilm());

        Assertions.assertTrue(violations.isEmpty());
    }

    @Test
    public void blankNameIsInvalid() {
        String[] blankNames = {null, "", " "};

        for (String name : blankNames) {
            Film film = createValidFilm();
            film.setName(name);

            Assertions.assertFalse(validator.validate(film).isEmpty());
        }
    }

    @Test
    public void description200CharsIsValid() {
        Film film = createValidFilm();
        film.setDescription("a".repeat(200));

        Assertions.assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    public void description201CharsIsInvalid() {
        Film film = createValidFilm();
        film.setDescription("a".repeat(201));

        Assertions.assertFalse(validator.validate(film).isEmpty());
    }

    @Test
    public void durationOneIsValid() {
        Film film = createValidFilm();
        film.setDuration(1);

        Assertions.assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    public void durationZeroIsInvalid() {
        Film film = createValidFilm();
        film.setDuration(0);

        Assertions.assertFalse(validator.validate(film).isEmpty());
    }

    @Test
    public void negativeDurationIsInvalid() {
        Film film = createValidFilm();
        film.setDuration(-1);

        Assertions.assertFalse(validator.validate(film).isEmpty());
    }

    @Test
    public void emptyFilmIsInvalid() {
        Assertions.assertFalse(validator.validate(new Film()).isEmpty());
    }

    @Test
    public void releaseDateOfFirstFilmIsValid() {
        Film film = createValidFilm();
        film.setReleaseDate(FIRST_FILM_RELEASE_DATE);

        Assertions.assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    public void releaseDateDayAfterFirstFilmIsValid() {
        Film film = createValidFilm();
        film.setReleaseDate(FIRST_FILM_RELEASE_DATE.plusDays(1));

        Assertions.assertTrue(validator.validate(film).isEmpty());
    }

    @Test
    public void releaseDateDayBeforeFirstFilmIsInvalid() {
        Film film = createValidFilm();
        film.setReleaseDate(FIRST_FILM_RELEASE_DATE.minusDays(1));

        Assertions.assertFalse(validator.validate(film).isEmpty());
    }

    @Test
    public void releaseDateLongBeforeFirstFilmIsInvalid() {
        LocalDate[] invalidDates = {LocalDate.of(1890, 3, 25), LocalDate.of(1, 1, 1)};

        for (LocalDate releaseDate : invalidDates) {
            Film film = createValidFilm();
            film.setReleaseDate(releaseDate);

            Assertions.assertFalse(validator.validate(film).isEmpty());
        }
    }

    @Test
    public void nullReleaseDateIsInvalid() {
        Film film = createValidFilm();
        film.setReleaseDate(null);

        Assertions.assertFalse(validator.validate(film).isEmpty());
    }
}
