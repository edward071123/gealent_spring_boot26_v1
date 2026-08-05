package mr.ed.gealent_spring_boot26_v1.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;

// 統一新增、修改與錯誤回應格式：
// message：放成功或錯誤的大項目訊息。
// errors：放細項錯誤；沒有錯誤時就是空物件 {}。
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"message", "errors"})
public class ApiResponse {

    private String message;

    private Map<String, String> errors;

    public ApiResponse(String message) {
        this.message = message;
        this.errors = new HashMap<>();
    }

    public ApiResponse(String message, Map<String, String> errors) {
        this.message = message;
        this.errors = errors == null ? new HashMap<>() : errors;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

}
