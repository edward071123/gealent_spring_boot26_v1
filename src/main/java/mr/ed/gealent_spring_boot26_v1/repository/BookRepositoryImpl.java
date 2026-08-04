package mr.ed.gealent_spring_boot26_v1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.jpa.EntityManagerFactoryUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.ArrayList;
import java.util.List;

// BookRepository 的手寫實作類別。
// Controller 注入的是 BookRepository interface，Spring 會找到這個 @Repository 實作類別放進去。
@Repository
public class BookRepositoryImpl implements BookRepository {

    // EntityManager 是 JPA 操作資料庫的核心工具，可以查詢、新增、更新、刪除 Entity。
    // @PersistenceContext 會請 Spring / JPA 注入目前 persistence context 對應的 EntityManager。
    @PersistenceContext
    private EntityManager entityManager;

    // PlatformTransactionManager 是 Spring 用來手動控制 transaction 的工具。
    // 這裡用它示範開 transaction、commit、rollback 的完整流程。
    private final PlatformTransactionManager transactionManager;

    public BookRepositoryImpl(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public List<Book> findAll() {
        // 使用原生 SQL 查詢 books 資料表。
        // createNativeQuery 的回傳型別比較模糊，所以先用 List<?> 接住。
        List<?> queryResults = entityManager
                .createNativeQuery("SELECT * FROM books", Book.class)
                .getResultList();

        // 再把每一筆 Object 明確轉成 Book。
        List<Book> books = new ArrayList<>();
        for (Object result : queryResults) {
            books.add((Book) result);
        }

        return books;
    }

    @Override
    public Book save(Book book) {
        // 1. 開 transaction：後面的資料庫操作會在這個 transaction 裡執行。
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());

        try {
            // 2. 呼叫真正的 save：新增或更新 Book。
            Book savedBook = doSave(book);

            // 3. 成功 commit：確認資料庫操作正式生效。
            transactionManager.commit(status);
            return savedBook;
        } catch (RuntimeException exception) {
            // 4. 失敗 rollback：只要 save 過程出錯，就把這次 transaction 做過的資料庫操作取消。
            if (!status.isCompleted()) {
                transactionManager.rollback(status);
            }

            // 5. 把底層 JPA / Hibernate 錯誤轉成 Spring 的 DataAccessException，方便 GlobalExceptionHandler 統一處理。
            throw convertToSpringException(exception);
        }
    }

    private Book doSave(Book book) {
        // id 是 null 代表新資料，用 persist 做 insert。
        if (book.getId() == null) {
            entityManager.persist(book);
            return book;
        }

        // id 不是 null 代表可能是既有資料，用 merge 做 update。
        return entityManager.merge(book);
    }

    private DataAccessException convertToSpringException(RuntimeException exception) {
        // Spring 提供的工具方法：把 JPA 常見錯誤轉成 Spring 的 DataAccessException。
        DataAccessException springException = EntityManagerFactoryUtils.convertJpaAccessExceptionIfPossible(exception);

        if (springException != null) {
            return springException;
        }

        // 如果 Spring 無法判斷是哪一種 JPA 錯誤，這裡給一個資料寫入失敗的通用錯誤。
        return new DataIntegrityViolationException("資料寫入失敗", exception);
    }

}
