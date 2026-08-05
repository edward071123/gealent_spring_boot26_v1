package mr.ed.gealent_spring_boot26_v1.controller;

import mr.ed.gealent_spring_boot26_v1.constant.ResponseMessages;
import mr.ed.gealent_spring_boot26_v1.entity.Book;
import mr.ed.gealent_spring_boot26_v1.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

	// MockMvc 可以測 controller，不需要真的啟動 HTTP server。
	@Autowired
	private MockMvc mockMvc;

	// 用假的 BookRepository 取代真的資料庫操作，讓 controller 測試不用依賴資料庫。
	@MockitoBean
	private BookRepository repository;

	@Test
	void getBooksReturnsSeededBooks() throws Exception {
		// 模擬 repository 回傳兩筆書籍資料。
		when(repository.findAll()).thenReturn(List.of(
				new Book("Test Book A", 100),
				new Book("Test Book B", 200)
		));

		// 呼叫 GET /books，並檢查回傳狀態與 JSON 內容是否符合上面模擬的資料。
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
	void getBooksByNameReturnsMatchingBooks() throws Exception {
		// 模擬依書名查詢，只回傳 name = Java 入門 的書籍。
		when(repository.findByName("Java 入門")).thenReturn(List.of(
				new Book("Java 入門", 500)
		));

		// 呼叫 GET /books/search?name=Java 入門，檢查是否真的走 repository.findByName(name)。
		mockMvc.perform(get("/books/search")
						.param("name", "Java 入門"))
				// 查詢成功時 HTTP 狀態碼是 200 OK。
				.andExpect(status().isOk())
				// 斷言回傳的 JSON 陣列中，有符合書名與價格的資料。
				.andExpect(jsonPath("$[*].name", hasItem("Java 入門")))
				.andExpect(jsonPath("$[*].price", hasItem(500)));
	}

	@Test
	void createBookReturnsCreatedBook() throws Exception {
		// 模擬 repository.save() 正常寫入，不需要真的連資料庫。
		when(repository.save(any(Book.class))).thenReturn(new Book("Created Book", 300));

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
			.andExpect(jsonPath("$.message").value(ResponseMessages.getMessage(ResponseMessages.CREATE_SUCCESS)));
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
		// 模擬 repository.save() 發生資料庫 constraint 或寫入失敗。
		when(repository.save(any(Book.class)))
				.thenThrow(new DataIntegrityViolationException(
						ResponseMessages.getMessage(ResponseMessages.DATABASE_WRITE_FAILED),
						new RuntimeException("duplicate key")
				));

		// request 本身合法，所以會進到 repository.save()，再觸發上面模擬的 DB 錯誤。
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
				));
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
				));
	}

}
