package com.redcy.webdev2.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.redcy.webdev2.model.Book;

@Controller
@RequestMapping("/books")
public class BookController {

    private final List<Book> books = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public BookController() {
        books.add(new Book(nextId.getAndIncrement(), "Clean Code", "Robert C. Martin", 2008));
        books.add(new Book(nextId.getAndIncrement(), "Effective Java", "Joshua Bloch", 2018));
        books.add(new Book(nextId.getAndIncrement(), "Spring in Action", "Craig Walls", 2022));
        books.add(new Book(nextId.getAndIncrement(), "Clean Architecture", "Robert C. Martin", 2017));
        books.add(new Book(nextId.getAndIncrement(), "Head First Java", "Kathy Sierra", 2022));
    }

    @GetMapping
    @ResponseBody
    public List<Book> getAllBooks(@RequestParam(name = "author", required = false) String author) {
        if (author == null || author.isBlank()) {
            return books;
        }
        String query = author.trim().toLowerCase();
        return books.stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(query))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable("id") Long id) {
        return books.stream()
                .filter(book -> book.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/view")
    public String getBookDetailView(@PathVariable("id") Long id, Model model) {
        Book book = books.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
        model.addAttribute("book", book);
        return "book-detail";
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String createBook(@ModelAttribute Book book) {
        book.setId(nextId.getAndIncrement());
        books.add(book);
        return "redirect:/books";
    }
}
