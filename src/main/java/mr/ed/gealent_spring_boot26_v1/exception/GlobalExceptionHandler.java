package mr.ed.gealent_spring_boot26_v1.exception;

import mr.ed.gealent_spring_boot26_v1.constant.ErrorMessages;
import mr.ed.gealent_spring_boot26_v1.response.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

// 統一處理 controller 層拋出的例外，讓 API 錯誤回應格式一致。
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 處理 @Valid 驗證失敗，把欄位錯誤訊息合併成統一的 message。
    // 例如 BookCreateRequest 的 name 或 price 不合法時，Spring 會丟 MethodArgumentNotValidException。
    @ExceptionHandler(MethodArgumentNotValidException.class)
    // request 格式正確，但是欄位內容不符合規則，所以回 422。
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ApiResponse handleValidationException(MethodArgumentNotValidException exception) {
        // 用 List 收集所有欄位錯誤訊息，不會漏掉同一欄位命中的多個驗證錯誤。
        List<String> errors = new ArrayList<>();

        // getFieldErrors() 會取出所有欄位驗證錯誤。
        List<FieldError> fieldErrors = new ArrayList<>(exception.getBindingResult().getFieldErrors());

        // Spring 回傳的錯誤順序不一定固定，所以先用欄位名稱排序，讓測試與 API 回應穩定。
        fieldErrors.sort((firstError, secondError) -> firstError.getField().compareTo(secondError.getField()));

        for (FieldError error : fieldErrors) {
            errors.add(ErrorMessages.getMessage(Integer.parseInt(error.getDefaultMessage())));
        }

        // 組成最後要回給前端的 message，例如：資料驗證失敗:書名必填、價格必須大於等於 1。
        String message = ErrorMessages.getMessage(ErrorMessages.VALIDATION_FAILED)
                + ":" + String.join("、", errors);
        return new ApiResponse(message);
    }

    // 處理資料庫 constraint 或寫入失敗，這類已進到資料層的錯誤回傳 400。
    // 例如 repository.save(book) 時違反資料庫限制，Spring 可能會丟 DataIntegrityViolationException。
    @ExceptionHandler(DataIntegrityViolationException.class)
    // 這類錯誤代表資料無法寫入資料庫，所以回 400。
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse handleDataIntegrityViolationException(DataIntegrityViolationException exception) {
        // DB 錯誤訊息統一從 ErrorMessages 取得。
        return new ApiResponse(ErrorMessages.getMessage(ErrorMessages.DATABASE_WRITE_FAILED));
    }

}
