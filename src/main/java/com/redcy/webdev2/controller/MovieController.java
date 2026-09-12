package com.redcy.webdev2.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.redcy.webdev2.model.Movie;
import com.redcy.webdev2.service.MovieService;

import jakarta.validation.Valid;

@Controller
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/movies";
    }

    @GetMapping("/movies")
    public String listMovies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        return "movies/list";
    }

    @GetMapping("/movies/new")
    public String showCreateForm(Model model) {
        model.addAttribute("movie", new Movie());
        model.addAttribute("isEdit", false);
        return "movies/form";
    }

    @PostMapping("/movies")
    public String createMovie(@Valid @ModelAttribute("movie") Movie movie,
                              BindingResult result,
                              Model model) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "movies/form";
        }
        movieService.createMovie(movie);
        return "redirect:/movies";
    }

    @GetMapping("/movies/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Optional<Movie> existing = movieService.getMovieById(id);
        if (existing.isEmpty()) {
            return "redirect:/movies";
        }
        model.addAttribute("movie", existing.get());
        model.addAttribute("isEdit", true);
        return "movies/form";
    }

    @PostMapping("/movies/{id}")
    public String updateMovie(@PathVariable("id") Long id,
                              @Valid @ModelAttribute("movie") Movie movie,
                              BindingResult result,
                              Model model) {
        if (result.hasErrors()) {
            movie.setId(id);
            model.addAttribute("isEdit", true);
            return "movies/form";
        }
        movieService.updateMovie(id, movie);
        return "redirect:/movies";
    }

    @PostMapping("/movies/{id}/delete")
    public String deleteMovie(@PathVariable("id") Long id) {
        movieService.deleteMovie(id);
        return "redirect:/movies";
    }
}
