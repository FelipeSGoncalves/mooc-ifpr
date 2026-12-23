package ifpr.edu.br.mooc.catalogo;

import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OptionalCampusTest extends IntegrationTest {

    private User admin;

    @BeforeEach
    void setUp() {
        admin = createUser(UserRole.ADMIN);
    }

    @Test
    void cursoPodeSerCriadoSemCampus() throws Exception {
        long courseId = json(save(HttpMethod.POST, "/courses", null).andExpect(status().isCreated())).get("id").asLong();

        assertTrue(course(admin, courseId).path("campus").isNull());
        assertTrue(listed("/courses?size=100", courseId).path("campus").isNull());
        assertTrue(listed("/courses?size=100&sortBy=popularity", courseId).path("campus").isNull());
    }

    @Test
    void campusPodeSerRetiradoEDevolvido() throws Exception {
        long courseId = createCourse(admin, 1);
        assertEquals(1, course(admin, courseId).get("campus").get("id").asLong());

        save(HttpMethod.PUT, "/courses/" + courseId, null).andExpect(status().isOk());
        assertTrue(course(admin, courseId).path("campus").isNull());

        save(HttpMethod.PUT, "/courses/" + courseId, 2L).andExpect(status().isOk());
        assertEquals(2, course(admin, courseId).get("campus").get("id").asLong());
    }

    @Test
    void campusInexistenteContinuaRecusado() throws Exception {
        save(HttpMethod.POST, "/courses", 9999L).andExpect(status().isNotFound());
    }

    private ResultActions save(HttpMethod method, String path, Long campusId) throws Exception {
        Map<String, Object> body = new HashMap<>(Map.of(
                "nome", "Curso sem campus",
                "descricao", "Descrição",
                "areaConhecimentoId", 1,
                "nomeProfessor", "Professora",
                "cargaHoraria", 40,
                "visivel", true));
        body.put("campusId", campusId);
        return call(method, path, admin, body);
    }

    private JsonNode listed(String path, long id) throws Exception {
        for (JsonNode item : json(call(HttpMethod.GET, path, admin, null).andExpect(status().isOk())).get("conteudo")) {
            if (item.get("id").asLong() == id) {
                return item;
            }
        }
        throw new AssertionError("Curso " + id + " não apareceu em " + path);
    }
}
