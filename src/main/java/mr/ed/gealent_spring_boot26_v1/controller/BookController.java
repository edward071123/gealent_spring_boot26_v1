package mr.ed.gealent_spring_boot26_v1.controller;

import jakarta.validation.Valid;
import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessages;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepository;
import mr.ed.gealent_spring_boot26_v1.request.BookCreateRequest;
import mr.ed.gealent_spring_boot26_v1.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookRepository repository;

    // 注入式
    public BookController(BookRepository repository) {
        this.repository = repository;
    }

    // 取得書籍列表。
    // 不帶 name：查詢全部書籍。
    // 範例：GET /books
    // 有帶 name：依書名查詢書籍。
    // 範例：GET /books?name=Java 入門
    @GetMapping
    public List<Book> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return repository.findByName(name);
        }

        return repository.findAll();
    }

    // 依 id 查詢單一本書。
    // 範例：GET /books/1
    @GetMapping("/{id}")
    public Object getById(@PathVariable Long id) {
        Book book = repository.findById(id);
        if (book == null) {
            return new HashMap<>();
        }

        return book;
    }

    // 新增一本書籍
    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalExceptionHandler 統一回應。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse create(@Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.create(book);
        return new ApiResponse(ResponseMessages.getMessage(ResponseMessages.CREATE_SUCCESS));
    }

    // 修改一本書籍。
    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalExceptionHandler 統一回應。
    @PutMapping("/{id}")
    public ApiResponse update(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.update(id, book);
        return new ApiResponse(ResponseMessages.getMessage(ResponseMessages.UPDATE_SUCCESS));
    }

}
