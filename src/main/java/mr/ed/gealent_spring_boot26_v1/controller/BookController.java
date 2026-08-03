package mr.ed.gealent_spring_boot26_v1.controller;

import mr.ed.gealent_spring_boot26_v1.model.Book;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookRepository repository;

    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Book> getAll() {
        return repository.findAll();
    }

}