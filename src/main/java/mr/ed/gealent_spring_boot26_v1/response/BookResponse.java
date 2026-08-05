package mr.ed.gealent_spring_boot26_v1.response;

import mr.ed.gealent_spring_boot26_v1.entity.Book;

// 書籍查詢 API 專用的 response。
// Book entity 裡面有 status、deletedAt 這種資料庫欄位，
// 但前端查詢書籍時只需要看到 id、name、price。
public class BookResponse {

    private Long id;

    private String name;

    private Integer price;

    public BookResponse(Book book) {
        this.id = book.getId();
        this.name = book.getName();
        this.price = book.getPrice();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getPrice() {
        return price;
    }

}
