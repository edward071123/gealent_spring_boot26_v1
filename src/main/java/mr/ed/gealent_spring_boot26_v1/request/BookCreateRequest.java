package mr.ed.gealent_spring_boot26_v1.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mr.ed.gealent_spring_boot26_v1.constant.ErrorMessages;

// 新增書籍時的 request body；細項 validation 直接放欄位錯誤訊息。
public class BookCreateRequest {

    // 書名不可為 null、空字串或只有空白。
    @NotBlank(message = ErrorMessages.BOOK_NAME_REQUIRED_CODE)
    private String name;

    // 價格必填，且最小值為 1。
    @NotNull(message = ErrorMessages.BOOK_PRICE_REQUIRED_CODE)
    @Min(value = 1, message = ErrorMessages.BOOK_PRICE_MIN_CODE)
    private Integer price;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

}
