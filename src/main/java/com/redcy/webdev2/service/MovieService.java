package com.redcy.webdev2.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.redcy.webdev2.model.Movie;
import com.redcy.webdev2.repository.MovieRepository;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Optional<Movie> getMovieById(Long id) {
        return movieRepository.findById(id);
    }

    public Movie createMovie(Movie movie) {
        normalize(movie);
        return movieRepository.save(movie);
    }

    public Optional<Movie> updateMovie(Long id, Movie movie) {
        normalize(movie);
        return movieRepository.update(id, movie);
    }

    public boolean deleteMovie(Long id) {
        return movieRepository.deleteById(id);
    }

    private void normalize(Movie movie) {
        if (movie.getTitle() != null) {
            movie.setTitle(movie.getTitle().trim());
        }
        if (movie.getDirector() != null) {
            movie.setDirector(movie.getDirector().trim());
        }
        if (movie.getGenre() != null) {
            movie.setGenre(movie.getGenre().trim());
        }
        if (movie.getNotes() != null) {
            movie.setNotes(movie.getNotes().trim());
        }
    }
}
