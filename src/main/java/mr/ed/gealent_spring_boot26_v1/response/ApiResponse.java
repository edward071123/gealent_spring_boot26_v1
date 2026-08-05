package mr.ed.gealent_spring_boot26_v1.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;

// 統一 API 回應格式：
// message：放成功或錯誤的大項目訊息。
// errors：放細項錯誤；沒有錯誤時就是空物件 {}。
// data：放查詢成功時要回傳的資料；新增、修改、刪除成功時不回 data。
//
// <T> 是 Java 泛型，代表 data 的資料型別。
// 例如：
// ApiResponse<BookResponse>       代表 data 是一本書。
// ApiResponse<List<BookResponse>> 代表 data 是多本書。
// ApiResponse<Void>               代表這個 response 沒有 data。
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"message", "errors", "data"})
public class ApiResponse<T> {

    // 大項目訊息，例如：新增成功、資料驗證失敗、資料寫入失敗。
    private String message;

    // 細項錯誤訊息。
    // 例如 validation 失敗時：
    // errors.name = 書名必填
    // errors.price = 價格必須大於等於 1
    private Map<String, String> errors;

    // 真正要回傳給前端的資料。
    // T 是什麼型別，data 就是什麼型別。
    private T data;

    // 給「成功但沒有 data」或「錯誤但沒有細項 errors」使用。
    // 例如新增成功、修改成功、刪除成功。
    public ApiResponse(String message) {
        this.message = message;
        this.errors = new HashMap<>();
    }

    // 給「錯誤且有細項 errors」使用。
    // 例如資料驗證失敗、資料庫寫入失敗。
    public ApiResponse(String message, Map<String, String> errors) {
        this.message = message;
        this.errors = errors == null ? new HashMap<>() : errors;
    }

    // 給「有 data 的 response」使用。
    // 例如 GET /books 查詢成功時：
    // message 放空字串，errors 放空 Map，data 放查詢結果。
    public ApiResponse(String message, Map<String, String> errors, T data) {
        this.message = message;
        this.errors = errors == null ? new HashMap<>() : errors;
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public T getData() {
        return data;
    }

}
