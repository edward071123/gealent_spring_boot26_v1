package mr.ed.gealent_spring_boot26_v1.response;

// 統一 API 回應格式：message 放要給呼叫端看的訊息。
public class ApiResponse {

    private String message;

    public ApiResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

}
