package mr.ed.gealent_spring_boot26_v1.constant;

import java.util.HashMap;
import java.util.Map;

// 集中管理 API 訊息；程式用 code 找 message，之後要支援多語系時可以依語系換不同 Map。
public final class ErrorMessages {

    public static final String CREATE_SUCCESS = "新增成功";
    public static final String UPDATE_SUCCESS = "修改成功";
    public static final String DELETE_SUCCESS = "刪除成功";

    // 10000 區間：request validation 相關錯誤。
    public static final int VALIDATION_FAILED = 10000; // validation 大項目錯誤。
    public static final int BOOK_NAME_REQUIRED = 10001; // 書名未填。
    public static final int BOOK_PRICE_REQUIRED = 10002; // 價格未填。
    public static final int BOOK_PRICE_MIN = 10003; // 價格小於允許的最小值。

    // validation annotation 的 message 只能放 String，所以另外準備 String 版本的錯誤碼。
    public static final String BOOK_NAME_REQUIRED_CODE = "10001";
    public static final String BOOK_PRICE_REQUIRED_CODE = "10002";
    public static final String BOOK_PRICE_MIN_CODE = "10003";

    // 20000 區間：資料庫寫入相關錯誤。
    public static final int DATABASE_WRITE_FAILED = 20000;

    private static final Map<Integer, String> ZH_TW_MESSAGES = createZhTwMessages();

    private static Map<Integer, String> createZhTwMessages() {
        Map<Integer, String> messages = new HashMap<>();
        messages.put(VALIDATION_FAILED, "資料驗證失敗");
        messages.put(BOOK_NAME_REQUIRED, "書名必填");
        messages.put(BOOK_PRICE_REQUIRED, "價格必填");
        messages.put(BOOK_PRICE_MIN, "價格必須大於等於 1");
        messages.put(DATABASE_WRITE_FAILED, "資料寫入失敗");
        return messages;
    }

    public static String getMessage(int code) {
        return ZH_TW_MESSAGES.get(code);
    }

}
