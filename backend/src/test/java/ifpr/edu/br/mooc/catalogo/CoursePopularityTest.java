package ifpr.edu.br.mooc.catalogo;

import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CoursePopularityTest extends IntegrationTest {

    private List<Long> created;

    /**
     * Cria cursos com 1, 3, 0, 1 e 2 inscritos, nesta ordem.
     */
    @BeforeEach
    void setUp() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        created = new ArrayList<>();
        for (int enrollments : new int[]{1, 3, 0, 1, 2}) {
            long courseId = createCourse(admin, 1);
            for (int i = 0; i < enrollments; i++) {
                enroll(createUser(UserRole.STUDENT), courseId);
            }
            created.add(courseId);
        }
    }

    @Test
    void ordenaPorNumeroDeInscritosNosDoisSentidos() throws Exception {
        assertEquals(positions(1, 4, 0, 3, 2), listed("direction=desc&size=1000"));
        assertEquals(positions(2, 0, 3, 4, 1), listed("direction=asc&size=1000"));
    }

    @Test
    void paginasJuntasFormamAListaCompleta() throws Exception {
        List<Long> paged = new ArrayList<>();
        int page = 0;
        JsonNode response;
        do {
            response = courses("direction=desc&size=3&page=" + page++);
            response.get("conteudo").forEach(course -> paged.add(course.get("id").asLong()));
        } while (!response.get("ultima").asBoolean());

        List<Long> complete = new ArrayList<>();
        courses("direction=desc&size=1000").get("conteudo").forEach(course -> complete.add(course.get("id").asLong()));
        assertEquals(complete, paged);
        assertEquals(complete.size(), response.get("totalElementos").asInt());
        assertEquals(0, courses("size=3&page=" + page).get("conteudo").size());
    }

    private List<Long> positions(int... indexes) {
        List<Long> ids = new ArrayList<>();
        for (int index : indexes) {
            ids.add(created.get(index));
        }
        return ids;
    }

    private List<Long> listed(String query) throws Exception {
        List<Long> ids = new ArrayList<>();
        for (JsonNode course : courses(query).get("conteudo")) {
            if (created.contains(course.get("id").asLong())) {
                ids.add(course.get("id").asLong());
            }
        }
        return ids;
    }

    private JsonNode courses(String query) throws Exception {
        return json(call(HttpMethod.GET, "/courses?sortBy=popularidade&" + query, null, null)
                .andExpect(status().isOk()));
    }
}
