package mr.ed.gealent_spring_boot26_v1.controller;

import jakarta.validation.Valid;
import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessages;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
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

    // 注入式
    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    // 取得所有的書籍
    @GetMapping
    public List<Book> getAll() {
        return repository.findAll();
    }

    // 依書名查詢書籍。
    // 範例：GET /books/search?name=Java 入門
    @GetMapping("/search")
    public List<Book> getByName(@RequestParam String name) {
        return repository.findByName(name);
    }

    // 新增一本書籍
    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalExceptionHandler 統一回應。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse create(@Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.save(book);
        return new ApiResponse(ResponseMessages.getMessage(ResponseMessages.CREATE_SUCCESS));
    }

}
