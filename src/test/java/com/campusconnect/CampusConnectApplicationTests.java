package com.campusconnect;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:campustest","spring.jpa.hibernate.ddl-auto=create-drop","campus.admin.password="})
@AutoConfigureMockMvc
class CampusConnectApplicationTests {
    @Autowired MockMvc mvc;
    @Test void anonymousRedirectsToLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/login")).andExpect(status().isOk());
    }
    @Test @WithMockUser(username="student",roles="STUDENT")
    void studentCanBrowseModules() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        for(String module: new String[]{"lost","complaints","events","notices"})
            mvc.perform(get("/module/"+module)).andExpect(status().isOk());
    }
    @Test @WithMockUser(username="student",roles="STUDENT")
    void studentCannotCreateNotice() throws Exception {
        mvc.perform(post("/module/notices/create").with(csrf())
            .param("title","Notice").param("location","Campus").param("description","Details"))
            .andExpect(status().isForbidden());
    }
    @Test @WithMockUser(username="student",roles="STUDENT")
    void studentCanReportItem() throws Exception {
        mvc.perform(post("/module/lost/create").with(csrf()).param("title","Test bag")
            .param("location","Library").param("description","Blue bag").param("type","Found"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(get("/module/lost")).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Test bag")));
    }
}
