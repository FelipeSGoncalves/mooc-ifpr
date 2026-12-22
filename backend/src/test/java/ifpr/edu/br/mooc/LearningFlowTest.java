package ifpr.edu.br.mooc;

import com.fasterxml.jackson.databind.JsonNode;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LearningFlowTest extends IntegrationTest {

    private User admin;
    private User student;

    @BeforeEach
    void setUp() {
        admin = createUser(UserRole.ADMIN);
        student = createUser(UserRole.STUDENT);
    }

    @Test
    void alunoSeInscreveUmaVezSo() throws Exception {
        long courseId = createCourse(admin, 1);
        enroll(student, courseId);

        call(HttpMethod.POST, "/enrollments", student, Map.of("cursoId", courseId)).andExpect(status().isConflict());
        call(HttpMethod.POST, "/enrollments", admin, Map.of("cursoId", courseId)).andExpect(status().isForbidden());
        call(HttpMethod.POST, "/enrollments", null, Map.of("cursoId", courseId)).andExpect(status().isForbidden());
    }

    @Test
    void cursoOcultoSoApareceParaAdminEInscritos() throws Exception {
        long courseId = createCourse(admin, 1);
        enroll(student, courseId);
        User outsider = createUser(UserRole.STUDENT);
        call(HttpMethod.PATCH, "/courses/" + courseId, admin, Map.of("visivel", false)).andExpect(status().isOk());

        String path = "/courses/" + courseId;
        call(HttpMethod.GET, path, null, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, path, outsider, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, path, student, null).andExpect(status().isOk());
        call(HttpMethod.GET, path, admin, null).andExpect(status().isOk());
        call(HttpMethod.POST, "/enrollments", outsider, Map.of("cursoId", courseId)).andExpect(status().isNotFound());
    }

    @Test
    void cursoConcluiSoDepoisDaUltimaAula() throws Exception {
        long courseId = createCourse(admin, 2);
        long enrollmentId = enroll(student, courseId);
        JsonNode lessons = course(student, courseId).get("aulas");

        completeLesson(student, enrollmentId, lessons.get(0).get("id").asLong());
        JsonNode halfway = course(student, courseId).get("inscricaoInfo");
        assertFalse(halfway.get("concluido").asBoolean());
        assertEquals(1, halfway.get("aulasConcluidas").asInt());

        completeLesson(student, enrollmentId, lessons.get(1).get("id").asLong());
        JsonNode finished = course(student, courseId).get("inscricaoInfo");
        assertTrue(finished.get("concluido").asBoolean());
        assertFalse(finished.get("concluidoEm").isNull());
    }

    @Test
    void progressoRecusaInscricaoDeOutroAlunoEAulaDeOutroCurso() throws Exception {
        long courseId = createCourse(admin, 1);
        long otherCourseId = createCourse(admin, 1);
        long enrollmentId = enroll(student, courseId);
        long lessonId = course(admin, courseId).get("aulas").get(0).get("id").asLong();
        long otherLessonId = course(admin, otherCourseId).get("aulas").get(0).get("id").asLong();
        Map<String, Object> done = Map.of("concluido", true);

        call(HttpMethod.POST, "/enrollments/" + enrollmentId + "/lessons/" + lessonId + "/progress",
                createUser(UserRole.STUDENT), done).andExpect(status().isUnauthorized());
        call(HttpMethod.POST, "/enrollments/" + enrollmentId + "/lessons/" + otherLessonId + "/progress",
                student, done).andExpect(status().is4xxClientError());

        assertEquals(0, course(student, courseId).get("inscricaoInfo").get("aulasConcluidas").asInt());
    }

    @Test
    void alunoNaoAlteraCursos() throws Exception {
        long courseId = createCourse(admin, 1);
        long lessonId = course(admin, courseId).get("aulas").get(0).get("id").asLong();

        call(HttpMethod.PATCH, "/courses/" + courseId, student, Map.of("visivel", false))
                .andExpect(status().isForbidden());
        call(HttpMethod.DELETE, "/courses/" + courseId + "/lessons/" + lessonId, student, null)
                .andExpect(status().isForbidden());
    }
}
