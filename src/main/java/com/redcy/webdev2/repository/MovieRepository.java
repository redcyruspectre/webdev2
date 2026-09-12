package com.redcy.webdev2.repository;

import java.util.List;
import java.util.Optional;

import com.redcy.webdev2.model.Movie;

public interface MovieRepository {

    List<Movie> findAll();

    Optional<Movie> findById(Long id);

    Movie save(Movie movie);

    Optional<Movie> update(Long id, Movie movie);

    boolean deleteById(Long id);
}
