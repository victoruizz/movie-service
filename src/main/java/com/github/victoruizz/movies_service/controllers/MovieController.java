package com.github.victoruizz.movies_service.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.victoruizz.movies_service.model.Movie;
import com.github.victoruizz.movies_service.repository.MovieRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/movie")
public class MovieController {
    @Autowired
    private MovieRepository repository;

    @GetMapping
    public ResponseEntity<List<Movie>> findAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Movie>> findByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(repository.findByGenreIgnoreCase(genre));
    }

    @PostMapping()
    public ResponseEntity<Movie> addMovie(@Valid @RequestBody Movie movie) {
        movie.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(movie));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Movie> findById(@PathVariable Long id) {
        return repository
                .findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Movie> update(@PathVariable Long id,
            @Valid @RequestBody Movie movie) {

        Optional<Movie> optMovie = repository.findById(id);

        if (optMovie.isPresent()) {
            movie.setId(id);
            Movie movieAlterado = repository.save(movie);
            return ResponseEntity.ok(movieAlterado);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
