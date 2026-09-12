package com.redcy.webdev2.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Movie {

    private Long id;

    @NotBlank(message = "Movie title is required.")
    @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters.")
    private String title;

    @NotBlank(message = "Director name is required.")
    @Size(min = 2, max = 80, message = "Director name must be between 2 and 80 characters.")
    private String director;

    @NotBlank(message = "Genre is required.")
    private String genre;

    @NotNull(message = "Release year is required.")
    @Min(value = 1888, message = "Release year must be 1888 or later.")
    @Max(value = 2030, message = "Release year cannot be later than 2030.")
    private Integer releaseYear;

    @NotNull(message = "Rating is required.")
    @Min(value = 1, message = "Rating must be at least 1.")
    @Max(value = 10, message = "Rating must be at most 10.")
    private Integer rating;

    @Size(max = 300, message = "Notes cannot exceed 300 characters.")
    private String notes;

    public Movie() {
    }

    public Movie(Long id, String title, String director, String genre, Integer releaseYear, Integer rating, String notes) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.rating = rating;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
