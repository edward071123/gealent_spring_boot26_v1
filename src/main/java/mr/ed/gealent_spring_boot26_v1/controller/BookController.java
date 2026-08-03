package mr.ed.gealent_spring_boot26_v1.controller;

import jakarta.validation.Valid;
import mr.ed.gealent_spring_boot26_v1.constant.ErrorMessages;
import mr.ed.gealent_spring_boot26_v1.model.Book;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepository;
import mr.ed.gealent_spring_boot26_v1.request.BookCreateRequest;
import mr.ed.gealent_spring_boot26_v1.response.ApiResponse;
import org.springframework.http.HttpStatus;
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

    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalExceptionHandler 統一回應。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse create(@Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.save(book);
        return new ApiResponse(ErrorMessages.CREATE_SUCCESS);
    }

}
