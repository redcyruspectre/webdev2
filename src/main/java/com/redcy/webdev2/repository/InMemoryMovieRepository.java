package com.redcy.webdev2.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.redcy.webdev2.model.Movie;

@Repository
public class InMemoryMovieRepository implements MovieRepository {

    private final Map<Long, Movie> storage = Collections.synchronizedMap(new LinkedHashMap<>());
    private final AtomicLong idGenerator = new AtomicLong(1);

    public InMemoryMovieRepository() {
        save(new Movie(null, "Inception", "Christopher Nolan", "Sci-Fi", 2010, 9, "Mind-bending dream heist thriller"));
        save(new Movie(null, "Spirited Away", "Hayao Miyazaki", "Animation", 2001, 10, "Studio Ghibli masterpiece"));
        save(new Movie(null, "Parasite", "Bong Joon-ho", "Thriller", 2019, 9, "Sharp social satire and suspense"));
        save(new Movie(null, "Interstellar", "Christopher Nolan", "Sci-Fi", 2014, 9, "Epic space exploration drama"));
    }

    @Override
    public List<Movie> findAll() {
        synchronized (storage) {
            return new ArrayList<>(storage.values());
        }
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Movie save(Movie movie) {
        long id = idGenerator.getAndIncrement();
        movie.setId(id);
        storage.put(id, movie);
        return movie;
    }

    @Override
    public Optional<Movie> update(Long id, Movie updated) {
        synchronized (storage) {
            if (!storage.containsKey(id)) {
                return Optional.empty();
            }
            updated.setId(id);
            storage.put(id, updated);
            return Optional.of(updated);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
