package pl.vistula.electronics;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {

    @Autowired
    MockMvc mvc;

    private static String body(String sku, String price) {
        return """
                {"sku":"%s","name":"Camera","description":"Test","category":"Photo","price":%s,
                 "stock":3,"brand":"Orbit","warrantyMonths":24}""".formatted(sku, price);
    }

    @Test
    void createReadUpdateDelete() throws Exception {
        String created = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("T-1", "100.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source.studentId").value("79789"))
                .andReturn().getResponse().getContentAsString();
        String url = "/api/products/" + JsonPath.read(created, "$.id");

        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body("T-1", "80.50")))
                .andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(jsonPath("$.price").value(80.5));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidAndDuplicateProducts() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("T-2", "-5")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.price").exists());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("EL-1001", "5")))
                .andExpect(status().isConflict());
    }

    @Test
    void localApiWorksWithoutPartner() throws Exception {
        mvc.perform(get("/api/external/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NOT_CONFIGURED"));
        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }

    @Test
    void otherDomainsCanReadButNotChange() throws Exception {
        mvc.perform(get("/api/products").header("Origin", "https://partner.example"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "*"));
        mvc.perform(post("/api/products").header("Origin", "https://partner.example")
                        .contentType(MediaType.APPLICATION_JSON).content(body("T-4", "5")))
                .andExpect(status().isForbidden());
    }
}
