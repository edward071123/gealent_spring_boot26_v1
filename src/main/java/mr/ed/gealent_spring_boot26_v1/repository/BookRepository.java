package mr.ed.gealent_spring_boot26_v1.repository;

import mr.ed.gealent_spring_boot26_v1.entity.Book;

import java.util.List;

public interface BookRepository {

    List<Book> findAll();

    Book save(Book book);

}
