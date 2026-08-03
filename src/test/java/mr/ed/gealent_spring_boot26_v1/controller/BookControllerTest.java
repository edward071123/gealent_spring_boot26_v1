package mr.ed.gealent_spring_boot26_v1.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BookControllerTest {

	// MockMvc 可以在測試中模擬 HTTP request，不需要真的啟動瀏覽器或外部 API 工具。
	@Autowired
	private MockMvc mockMvc;

	@Test
	void getBooksReturnsSeededBooks() throws Exception {
		// 呼叫 GET /books，並檢查回傳狀態與 JSON 內容是否符合測試 seed 資料。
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

}
