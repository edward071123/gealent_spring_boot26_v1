package mr.ed.gealent_spring_boot26_v1.repository;

import mr.ed.gealent_spring_boot26_v1.entity.Book;

import java.util.List;

public interface BookRepository {

    List<Book> findAll();

    List<Book> findByName(String name);

    Book findById(Long id);

    Book create(Book book);

    Book update(Long id, Book book);

    void delete(Long id);

}
