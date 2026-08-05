package mr.ed.gealent_spring_boot26_v1.entity;

import jakarta.persistence.*;
import mr.ed.gealent_spring_boot26_v1.constant.StatusConstant;

import java.time.LocalDateTime;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer price;

    // 1 代表存在，2 代表已刪除。
    @Column(nullable = false)
    private Byte status = StatusConstant.ON;

    // 軟刪除時間；資料還沒被刪除時是 null。
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Book() {
    }

    public Book(String name, Integer price) {
        this.name   = name;
        this.price  = price;
        this.status = StatusConstant.ON;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return this.price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
