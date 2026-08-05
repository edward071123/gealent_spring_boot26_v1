package mr.ed.gealent_spring_boot26_v1.repository;

import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessageConstant;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import mr.ed.gealent_spring_boot26_v1.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

// 測試用的假 Repository。
// 目的：ControllerTest 不連資料庫，也不用 Mockito。
public class BookRepositoryTest implements BookRepository {

    @Override
    public List<Book> findAll() {
        return List.of(
                createBook(1L, "Test Book A", 100),
                createBook(2L, "Test Book B", 200)
        );
    }

    @Override
    public List<Book> findByName(String name) {
        if ("Java 入門".equals(name)) {
            return List.of(createBook(3L, "Java 入門", 500));
        }

        return List.of();
    }

    @Override
    public Book findById(Long id) {
        if (id == 1L) {
            return createBook(1L, "Test Book A", 100);
        }

        return null;
    }

    @Override
    public Book create(Book book) {
        if ("Database Error Book".equals(book.getName())) {
            throw new DataIntegrityViolationException(
                    ResponseMessageConstant.getMessage(ResponseMessageConstant.DATABASE_WRITE_FAILED),
                    new RuntimeException("duplicate key")
            );
        }

        return book;
    }

    @Override
    public Book update(Long id, Book book) {
        if (id == 999L) {
            throw new ResourceNotFoundException("book", ResponseMessageConstant.BOOK_NOT_FOUND);
        }

        book.setId(id);
        return book;
    }

    @Override
    public void delete(Long id) {
        if (id == 999L) {
            throw new ResourceNotFoundException("book", ResponseMessageConstant.BOOK_NOT_FOUND);
        }
    }

    private Book createBook(Long id, String name, Integer price) {
        Book book = new Book(name, price);
        book.setId(id);
        return book;
    }

}
