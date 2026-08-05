package mr.ed.gealent_spring_boot26_v1.controller;

import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessages;
import mr.ed.gealent_spring_boot26_v1.exception.GlobalExceptionHandler;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepositoryTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookControllerTest {

	// MockMvc 可以測 controller，不需要真的啟動 HTTP server，也不需要 Spring Boot 測試環境。
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		// 建立 Bean Validation 驗證器，讓 @Valid 在 standalone MockMvc 裡也會生效。
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();

		// 直接 new Controller，並把手寫的 BookRepositoryTest 注入進去。
		BookController controller = new BookController(new BookRepositoryTest());

		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				// 加入全域例外處理器，測試才會吃到 GlobalExceptionHandler 的統一錯誤回應。
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	void getBooksReturnsSeededBooks() throws Exception {
		// 呼叫 GET /books，BookRepositoryTest 會回傳兩筆固定書籍資料。
		mockMvc.perform(get("/books"))
			// 斷言 HTTP 狀態碼是 200 OK。
			.andExpect(status().isOk())
			// 斷言回傳的 JSON 陣列中，有 name = Test Book A / Test Book B 的資料。
			.andExpect(jsonPath("$[*].name", hasItem("Test Book A")))
			.andExpect(jsonPath("$[*].name", hasItem("Test Book B")))
			// 斷言回傳的 JSON 陣列中，有 price = 100 / 200 的資料。
			.andExpect(jsonPath("$[*].price", hasItem(100)))
			.andExpect(jsonPath("$[*].price", hasItem(200)));
	}

	@Test
	void getBookByIdReturnsBook() throws Exception {
		// 呼叫 GET /books/1，BookRepositoryTest 會回傳 id = 1 的書籍。
		mockMvc.perform(get("/books/1"))
				// 查詢成功時 HTTP 狀態碼是 200 OK。
				.andExpect(status().isOk())
				// 斷言回傳的單一物件內容。
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Test Book A"))
				.andExpect(jsonPath("$.price").value(100));
	}

	@Test
	void getBookByIdReturnsEmptyObjectWhenBookDoesNotExist() throws Exception {
		// 呼叫 GET /books/999，BookRepositoryTest 會丟查不到資料的例外。
		// Controller 會把 get by id 的查不到改成空物件 {}。
		mockMvc.perform(get("/books/999"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(anEmptyMap()));
	}

	@Test
	void getBooksByNameReturnsMatchingBooks() throws Exception {
		// 呼叫 GET /books?name=Java 入門，BookRepositoryTest 會依書名回傳資料。
		mockMvc.perform(get("/books")
						.param("name", "Java 入門"))
				// 查詢成功時 HTTP 狀態碼是 200 OK。
				.andExpect(status().isOk())
				// 斷言回傳的 JSON 陣列中，有符合書名與價格的資料。
				.andExpect(jsonPath("$[*].name", hasItem("Java 入門")))
				.andExpect(jsonPath("$[*].price", hasItem(500)));
	}

	@Test
	void createBookReturnsCreatedBook() throws Exception {
		// 呼叫 POST /books，送出合法的新增書籍 JSON。
		mockMvc.perform(post("/books")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Created Book",
						  "price": 300
						}
						"""))
			// 新增成功時 HTTP 狀態碼應該是 201 Created。
			.andExpect(status().isCreated())
			// 成功訊息統一從 ResponseMessages 取得，避免測試和程式訊息不同步。
			.andExpect(jsonPath("$.message").value(ResponseMessages.getMessage(ResponseMessages.CREATE_SUCCESS)))
			// 新增成功不回 data，只保留空 errors。
			.andExpect(jsonPath("$.errors").value(anEmptyMap()))
			.andExpect(jsonPath("$.data").doesNotExist());
	}

	@Test
	void createBookReturnsValidationMessages() throws Exception {
		// 呼叫 POST /books，故意送出不合法資料：空書名與價格 0。
		mockMvc.perform(post("/books")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "",
						  "price": 0
						}
						"""))
			// request 格式正確，但欄位內容不合法，所以回 422。
			.andExpect(status().isUnprocessableContent())
			// message 放大項目錯誤。
			.andExpect(jsonPath("$.message").value(ResponseMessages.getMessage(ResponseMessages.VALIDATION_FAILED)))
			// errors 用欄位名稱當 key，所以不怕錯誤順序不同造成測試不穩。
			.andExpect(jsonPath("$.errors.name").value(ResponseMessages.getMessage(ResponseMessages.BOOK_NAME_REQUIRED)))
			.andExpect(jsonPath("$.errors.price").value(ResponseMessages.getMessage(ResponseMessages.BOOK_PRICE_MIN)));
	}

	@Test
	void createBookReturnsBadRequestWhenDatabaseWriteFails() throws Exception {
		// request 本身合法，所以會進到 repository.create()。
		// BookRepositoryTest 看到書名是 Database Error Book，就會模擬 DB 寫入失敗。
		mockMvc.perform(post("/books")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Database Error Book",
								  "price": 300
								}
								"""))
				// DB 寫入失敗統一回 400。
				.andExpect(status().isBadRequest())
				// DB 錯誤訊息統一從 ResponseMessages 取得。
				.andExpect(jsonPath("$.message").value(
						ResponseMessages.getMessage(ResponseMessages.DATABASE_WRITE_FAILED)
				))
				// errors 放資料庫細項錯誤，duplicate key 對應 DATABASE_DUPLICATE_KEY。
				.andExpect(jsonPath("$.errors.database").value(
						ResponseMessages.getMessage(ResponseMessages.DATABASE_DUPLICATE_KEY)
				));
	}

	@Test
	void updateBookReturnsUpdatedMessage() throws Exception {
		// 呼叫 PUT /books/1，送出合法的修改書籍 JSON。
		mockMvc.perform(put("/books/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Updated Book",
								  "price": 400
								}
								"""))
				// 修改成功時 HTTP 狀態碼是 200 OK。
				.andExpect(status().isOk())
				// 成功訊息統一從 ResponseMessages 取得。
				.andExpect(jsonPath("$.message").value(
						ResponseMessages.getMessage(ResponseMessages.UPDATE_SUCCESS)
				))
				// 修改成功不回 data，只保留空 errors。
				.andExpect(jsonPath("$.errors").value(anEmptyMap()))
				.andExpect(jsonPath("$.data").doesNotExist());
	}

	@Test
	void updateBookReturnsBadRequestWhenBookDoesNotExist() throws Exception {
		// 呼叫 PUT /books/999，BookRepositoryTest 會丟查不到資料的例外。
		// update 查不到資料時，GlobalExceptionHandler 會回 400 與書籍細項錯誤。
		mockMvc.perform(put("/books/999")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Updated Book",
								  "price": 400
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						ResponseMessages.getMessage(ResponseMessages.RESOURCE_NOT_FOUND)
				))
				.andExpect(jsonPath("$.errors.book").value(
						ResponseMessages.getMessage(ResponseMessages.BOOK_NOT_FOUND)
				))
				// 修改失敗不是 GET 查詢回應，所以不回 data。
				.andExpect(jsonPath("$.data").doesNotExist());
	}

	@Test
	void booksReturnsMethodNotAllowedWhenHttpMethodIsNotSupported() throws Exception {
		// /books 目前支援 GET 和 POST，故意使用 PUT 來模擬 HTTP method 用錯。
		mockMvc.perform(put("/books")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Updated Book",
								  "price": 300
								}
								"""))
				// API 路徑存在，但是 HTTP method 不支援，所以回 405。
				.andExpect(status().isMethodNotAllowed())
				// method 錯誤訊息統一從 ResponseMessages 取得。
				.andExpect(jsonPath("$.message").value(
						ResponseMessages.getMessage(ResponseMessages.METHOD_NOT_ALLOWED)
				))
				.andExpect(jsonPath("$.errors").value(anEmptyMap()));
	}

	@Test
	void returnsNotFoundWhenApiPathDoesNotExist() throws Exception {
		// 故意呼叫不存在的 API 路徑，模擬 404。
		mockMvc.perform(get("/bookssss"))
				// 找不到 API 路徑，所以回 404。
				.andExpect(status().isNotFound())
				// 404 訊息統一從 ResponseMessages 取得。
				.andExpect(jsonPath("$.message").value(
						ResponseMessages.getMessage(ResponseMessages.NOT_FOUND)
				))
				.andExpect(jsonPath("$.errors").value(anEmptyMap()));
	}

}
