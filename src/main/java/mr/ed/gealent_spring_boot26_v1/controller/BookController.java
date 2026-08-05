package mr.ed.gealent_spring_boot26_v1.controller;

import jakarta.validation.Valid;
import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessageConstant;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepository;
import mr.ed.gealent_spring_boot26_v1.request.BookCreateRequest;
import mr.ed.gealent_spring_boot26_v1.response.ApiResponse;
import mr.ed.gealent_spring_boot26_v1.response.BookResponse;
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
    public ApiResponse<List<BookResponse>> getAll(@RequestParam(required = false) String name) {
        List<Book> books;
        if (name != null && !name.isBlank()) {
            books = repository.findByName(name);
        } else {
            books = repository.findAll();
        }

        // GET 統一回 message、errors、data 格式。
        return new ApiResponse<List<BookResponse>>("", new HashMap<>(), toBookResponses(books));
    }

    // 依 id 查詢單一本書。
    // 範例：GET /books/1
    @GetMapping("/{id}")
    public ApiResponse<?> getById(@PathVariable Long id) {
        Book book = repository.findById(id);
        if (book == null) {
            // GET by id 查不到資料時，仍回統一格式，data 給空物件 {}。
            return new ApiResponse<HashMap<String, String>>("", new HashMap<>(), new HashMap<>());
        }

        return new ApiResponse<BookResponse>("", new HashMap<>(), new BookResponse(book));
    }

    // 新增一本書籍
    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalException 統一回應。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> create(@Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.create(book);
        return new ApiResponse<Void>(ResponseMessageConstant.getMessage(ResponseMessageConstant.CREATE_SUCCESS));
    }

    // 修改一本書籍。
    // @Valid 會觸發 BookCreateRequest 上的驗證規則；驗證失敗會交給 GlobalException 統一回應。
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
        Book book = new Book(request.getName(), request.getPrice());
        repository.update(id, book);
        return new ApiResponse<Void>(ResponseMessageConstant.getMessage(ResponseMessageConstant.UPDATE_SUCCESS));
    }

    // 軟刪除一本書籍。
    // 資料不會真的從資料庫刪除，只會把 status 改成 2，並寫入 deleted_at。
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        repository.delete(id);
        return new ApiResponse<Void>(ResponseMessageConstant.getMessage(ResponseMessageConstant.DELETE_SUCCESS));
    }

    private List<BookResponse> toBookResponses(List<Book> books) {
        return books.stream()
                .map(BookResponse::new)
                .toList();
    }

}
