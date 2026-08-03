package mr.ed.gealent_spring_boot26_v1.repository;

import mr.ed.gealent_spring_boot26_v1.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

}
