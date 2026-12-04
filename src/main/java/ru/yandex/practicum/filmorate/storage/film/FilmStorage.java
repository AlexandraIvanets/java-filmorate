package ru.yandex.practicum.filmorate.storage.film;

import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;

public interface FilmStorage {
    Film getFilm(Long id);

    Collection<Film> getFilms();

    Film addFilm(Film film);

    Film updateFilm(Film newFilm);

    void deleteFilm(Long id);
}
