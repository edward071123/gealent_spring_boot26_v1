package mr.ed.gealent_spring_boot26_v1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessageConstant;
import mr.ed.gealent_spring_boot26_v1.constant.StatusConstant;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import mr.ed.gealent_spring_boot26_v1.exception.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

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

    private static final Logger logger = LoggerFactory.getLogger(BookRepositoryImpl.class);

    public BookRepositoryImpl(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public List<Book> findAll() {
        // 使用原生 SQL 查詢 books 資料表。
        // createNativeQuery 的回傳型別比較模糊，所以先用 List<?> 接住。
        List<?> queryResults = entityManager
                .createNativeQuery("SELECT * FROM books WHERE status = ?", Book.class)
                .setParameter(1, StatusConstant.ON)
                .getResultList();

        return convertToBooks(queryResults);
    }

    @Override
    public List<Book> findByName(String name) {
        // 使用原生 SQL 依書名查詢 books 資料表。
        // ? 是參數位置，setParameter(1, name) 會把第一個 ? 換成 name 的值。
        List<?> queryResults = entityManager
                .createNativeQuery("SELECT * FROM books WHERE status = ? AND name = ?", Book.class)
                .setParameter(1, StatusConstant.ON)
                .setParameter(2, name)
                .getResultList();

        return convertToBooks(queryResults);
    }

    @Override
    public Book findById(Long id) {
        // 用主鍵 id 查詢 Book。
        // EntityManager.find(類別, 主鍵值) 是 JPA 依主鍵查詢資料的基本寫法。
        Book book = entityManager.find(Book.class, id);

        if (isNotExists(book)) {
            return null;
        }

        return book;
    }

    @Override
    public Book create(Book book) {
        // 1. 開 transaction：後面的資料庫操作會在這個 transaction 裡執行。
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());

        try {
            // 2. 新增 Book。這個版本目前只做新增，不處理更新。
            entityManager.persist(book);

            // 3. 成功 commit：確認資料庫操作正式生效。
            transactionManager.commit(status);
            return book;
        } catch (RuntimeException exception) {
            // 4. 失敗 rollback：只要 create 過程出錯，就把這次 transaction 做過的資料庫操作取消。
            transactionManager.rollback(status);
            logger.error("BOOK_CREATE_DATABASE_WRITE_FAILED", exception);

            // 5. 統一丟資料寫入失敗，讓 GlobalException 判斷資料庫細項錯誤。
            throw new DataIntegrityViolationException(
                    ResponseMessageConstant.getMessage(ResponseMessageConstant.DATABASE_WRITE_FAILED),
                    exception
            );
        }
    }

    @Override
    public Book update(Long id, Book book) {
        // 1. 開 transaction：後面的資料庫操作會在這個 transaction 裡執行。
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());

        try {
            // 2. 先用 id 查出資料庫裡原本的 Book。
            Book existingBook = entityManager.find(Book.class, id);

            if (isNotExists(existingBook)) {
                throw new ResourceNotFoundException("book", ResponseMessageConstant.BOOK_NOT_FOUND);
            }

            // 3. 只修改允許被更新的欄位。
            existingBook.setName(book.getName());
            existingBook.setPrice(book.getPrice());

            // 4. 成功 commit：JPA 會把 managed entity 的變更同步成 update SQL。
            transactionManager.commit(status);
            return existingBook;
        } catch (ResourceNotFoundException exception) {
            // 5. 失敗 rollback：只要 update 過程出錯，就把這次 transaction 做過的資料庫操作取消。
            transactionManager.rollback(status);

            // 6. 查不到資料時 rollback，並原樣丟出去給 GlobalException 回 400。
            throw exception;
        } catch (RuntimeException exception) {
            // 5. 失敗 rollback：只要 update 過程出錯，就把這次 transaction 做過的資料庫操作取消。
            transactionManager.rollback(status);
            logger.error("BOOK_UPDATE_DATABASE_WRITE_FAILED", exception);

            // 6. 統一丟資料寫入失敗，讓 GlobalException 判斷資料庫細項錯誤。
            throw new DataIntegrityViolationException(
                    ResponseMessageConstant.getMessage(ResponseMessageConstant.DATABASE_WRITE_FAILED),
                    exception
            );
        }
    }

    @Override
    public void delete(Long id) {
        // 1. 開 transaction：後面的資料庫操作會在這個 transaction 裡執行。
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());

        try {
            // 2. 先查出要刪除的 Book。
            Book existingBook = entityManager.find(Book.class, id);

            if (isNotExists(existingBook)) {
                throw new ResourceNotFoundException("book", ResponseMessageConstant.BOOK_NOT_FOUND);
            }

            // 3. 軟刪除：不刪資料列，只把狀態改成刪除，並記錄刪除時間。
            existingBook.setStatus(StatusConstant.OFF);
            existingBook.setDeletedAt(LocalDateTime.now());

            // 4. 成功 commit：JPA 會把 managed entity 的變更同步成 update SQL。
            transactionManager.commit(status);
        } catch (ResourceNotFoundException exception) {
            // 5. 查不到資料時 rollback，並原樣丟出去給 GlobalException 回 400。
            transactionManager.rollback(status);
            throw exception;
        } catch (RuntimeException exception) {
            // 5. 其他資料庫錯誤 rollback。
            transactionManager.rollback(status);
            logger.error("BOOK_DELETE_DATABASE_WRITE_FAILED", exception);

            // 6. 統一丟資料寫入失敗，讓 GlobalException 判斷資料庫細項錯誤。
            throw new DataIntegrityViolationException(
                    ResponseMessageConstant.getMessage(ResponseMessageConstant.DATABASE_WRITE_FAILED),
                    exception
            );
        }
    }

    // 判斷這本書是否「不能再操作」。
    // 會回傳 true 的情況：
    // 1. book == null：資料庫查不到這筆書籍資料。
    // 2. book.getStatus() == null：資料狀態不完整，無法判斷是不是正常資料。
    // 3. book.getStatus() != StatusConstant.ON：資料不是啟用狀態，通常代表已被軟刪除。
    // 以上情況都視為找不到可操作的書籍。
    private boolean isNotExists(Book book) {
        if (book == null) {
            return true;
        }

        if (book.getStatus() == null) {
            return true;
        }

        if (book.getStatus() != StatusConstant.ON) {
            return true;
        }

        return false;
    }

    // createNativeQuery 的結果型別是 List<?>，這裡統一把每一筆資料轉成 Book。
    private List<Book> convertToBooks(List<?> queryResults) {
        List<Book> books = new ArrayList<>();

        for (Object result : queryResults) {
            books.add((Book) result);
        }

        return books;
    }

}
