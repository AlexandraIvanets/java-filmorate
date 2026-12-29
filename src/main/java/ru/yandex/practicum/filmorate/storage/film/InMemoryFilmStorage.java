package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.ConditionsNotMetException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Long, Film> films = new HashMap<>();

    @Override
    public Film getFilm(Long id) {
        log.debug("Get film by id: {}", id);
        if (id == null) {
            log.warn("id is null");
            throw new ConditionsNotMetException("Id должен быть указан");
        }
        if (films.containsKey(id)) {
            log.debug("Film exists");
            return films.get(id);
        }
        log.warn("Film's id wasn't found");
        throw new NotFoundException("Фильм с id = " + id + " не найден");
    }

    @Override
    public Collection<Film> getFilms() {
        log.debug("Find all films, in total: {}", films.size());
        return films.values();
    }

    @Override
    public Film addFilm(Film film) {
        log.debug("Create new film: {}", film);
        film.setId(getNextId());
        films.put(film.getId(), film);
        log.info("Created film: {}", film);
        return film;
    }

    @Override
    public Film updateFilm(Film newFilm) {
        log.debug("Update film: {}", newFilm);
        Film oldFilm = getFilm(newFilm.getId());
        oldFilm.setName(newFilm.getName());
        oldFilm.setDescription(newFilm.getDescription());
        oldFilm.setReleaseDate(newFilm.getReleaseDate());
        oldFilm.setDuration(newFilm.getDuration());
        log.info("Updated film: {}", oldFilm);
        return oldFilm;
    }

    private long getNextId() {
        long currentMaxId = films.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0L);
        return ++currentMaxId;
    }

    @Override
    public void deleteFilm(Long id) {
        log.debug("Delete film by id: {}", id);
        getFilm(id);
        films.remove(id);
        log.info("Deleted film with id: {}", id);
    }
}
