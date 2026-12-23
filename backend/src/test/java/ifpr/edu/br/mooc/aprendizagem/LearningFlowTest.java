package ifpr.edu.br.mooc.aprendizagem;

import tools.jackson.databind.JsonNode;
import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
        call(HttpMethod.POST, "/enrollments", null, Map.of("cursoId", courseId)).andExpect(status().isUnauthorized());
    }

    @Test
    void cursoSemFotoNaoDevolveUrlEmMeusCursos() throws Exception {
        long courseId = createCourse(admin, 1);
        enroll(student, courseId);

        JsonNode courses = json(call(HttpMethod.GET, "/enrollments/my-courses", student, null)
                .andExpect(status().isOk())).get("conteudo");
        assertEquals(courseId, courses.get(0).get("cursoId").asLong());
        assertTrue(courses.get(0).get("miniatura").isNull());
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
    void aulaSoConcluiDepoisDe80PorCentoDoVideo() throws Exception {
        long courseId = createCourse(admin, 1);
        long enrollmentId = enroll(student, courseId);
        long lessonId = course(student, courseId).get("aulas").get(0).get("id").asLong();

        markLesson(student, enrollmentId, lessonId, true).andExpect(status().isBadRequest());

        // Declarar tempo que ainda não passou não adianta, nem repetindo o envio
        for (int i = 0; i < 5; i++) {
            assertFalse(reportWatchTime(student, enrollmentId, lessonId, LESSON_SECONDS).get("concluido").asBoolean());
        }

        letTimePass(enrollmentId, lessonId, 60);
        assertFalse(reportWatchTime(student, enrollmentId, lessonId, 79).get("concluido").asBoolean());
        letTimePass(enrollmentId, lessonId, 60);
        assertTrue(reportWatchTime(student, enrollmentId, lessonId, 80).get("concluido").asBoolean());
    }

    @Test
    void aulaAssistidaPodeSerDesmarcadaEMarcadaDeNovo() throws Exception {
        long courseId = createCourse(admin, 2);
        long enrollmentId = enroll(student, courseId);
        long lessonId = course(student, courseId).get("aulas").get(0).get("id").asLong();
        completeLesson(student, enrollmentId, lessonId);

        markLesson(student, enrollmentId, lessonId, false).andExpect(status().isOk());
        assertFalse(reportWatchTime(student, enrollmentId, lessonId, LESSON_SECONDS).get("concluido").asBoolean());
        markLesson(student, enrollmentId, lessonId, true).andExpect(status().isOk());

        assertTrue(course(student, courseId).get("aulas").get(0).get("concluido").asBoolean());
    }

    @Test
    void trocarOVideoDescartaADuracaoAntiga() throws Exception {
        long courseId = createCourse(admin, 1);
        String path = "/courses/" + courseId + "/lessons/"
                + course(admin, courseId).get("aulas").get(0).get("id").asLong();

        assertEquals(LESSON_SECONDS, json(call(HttpMethod.PUT, path, admin, Map.of("titulo", "Novo título",
                "descricao", "Descrição", "urlVideo", "https://www.youtube.com/watch?v=abc")))
                .get("duracaoSegundos").asInt());
        assertTrue(json(call(HttpMethod.PUT, path, admin, Map.of("titulo", "Novo título",
                "descricao", "Descrição", "urlVideo", "https://www.youtube.com/watch?v=outro")))
                .get("duracaoSegundos").isNull());
    }

    @Test
    void aulaAdicionadaDepoisNaoDesfazAConclusao() throws Exception {
        long courseId = createCourse(admin, 1);
        long enrollmentId = enroll(student, courseId);
        completeLesson(student, enrollmentId, course(student, courseId).get("aulas").get(0).get("id").asLong());
        String completedAt = course(student, courseId).get("inscricaoInfo").get("concluidoEm").asText();

        addLesson(admin, courseId, "Aula extra");
        JsonNode updated = course(student, courseId);
        assertTrue(updated.get("inscricaoInfo").get("concluido").asBoolean());

        completeLesson(student, enrollmentId, updated.get("aulas").get(1).get("id").asLong());
        assertEquals(completedAt, course(student, courseId).get("inscricaoInfo").get("concluidoEm").asText());
    }

    @Test
    void enviosSimultaneosNaoDuplicamRegistros() throws Exception {
        long courseId = createCourse(admin, 1);
        Callable<Integer> enrollment = () -> call(HttpMethod.POST, "/enrollments", student,
                Map.of("cursoId", courseId)).andReturn().getResponse().getStatus();
        List<Integer> statuses = runTogether(enrollment);
        assertEquals(1, statuses.stream().filter(status -> status == 201).count());
        assertEquals(statuses.size() - 1, statuses.stream().filter(status -> status == 409).count());

        JsonNode course = course(student, courseId);
        long enrollmentId = course.get("inscricaoInfo").get("inscricaoId").asLong();
        long lessonId = course.get("aulas").get(0).get("id").asLong();
        runTogether(() -> reportWatchTime(student, enrollmentId, lessonId, 0));

        letTimePass(enrollmentId, lessonId, LESSON_SECONDS);
        runTogether(() -> reportWatchTime(student, enrollmentId, lessonId, LESSON_SECONDS));

        assertEquals(1, count("progresso_aula", enrollmentId));
        assertEquals(1, count("solicitacao_certificado", enrollmentId));
    }

    @Test
    void listaDeCursosConsideraAInscricao() throws Exception {
        long hiddenId = createCourse(admin, 1);
        long openId = createCourse(admin, 1);
        long enrollmentId = enroll(student, hiddenId);
        call(HttpMethod.PATCH, "/courses/" + hiddenId, admin, Map.of("visivel", false)).andExpect(status().isOk());
        User outsider = createUser(UserRole.STUDENT);

        for (String sort : List.of("id", "popularidade")) {
            Map<Long, JsonNode> all = courses(student, sort, "");
            assertEquals(enrollmentId, all.get(hiddenId).get("enrollmentId").asLong());
            assertTrue(all.get(openId).get("enrollmentId").isNull());
            assertEquals(Set.of(hiddenId), courses(student, sort, "&enrolled=true").keySet());
            assertEquals(Set.of(hiddenId), courses(student, sort, "&visible=false").keySet());

            Set<Long> notEnrolled = courses(student, sort, "&enrolled=false").keySet();
            assertTrue(notEnrolled.contains(openId));
            assertFalse(notEnrolled.contains(hiddenId));

            assertTrue(courses(outsider, sort, "&enrolled=true").isEmpty());
            assertTrue(courses(outsider, sort, "&visible=false").isEmpty());
            assertTrue(courses(outsider, sort, "&enrolled=false").containsKey(openId));
            assertTrue(courses(admin, sort, "&visible=false").containsKey(hiddenId));
            for (User user : new User[]{outsider, null}) {
                assertTrue(courses(user, sort, "").containsKey(openId));
                assertFalse(courses(user, sort, "").containsKey(hiddenId));
            }
        }
    }

    private Map<Long, JsonNode> courses(User user, String sort, String filter) throws Exception {
        JsonNode content = json(call(HttpMethod.GET, "/courses?size=1000&sortBy=" + sort + filter, user, null)
                .andExpect(status().isOk())).get("conteudo");
        Map<Long, JsonNode> byId = new HashMap<>();
        content.forEach(course -> byId.put(course.get("id").asLong(), course));
        return byId;
    }

    @Test
    void aulasDeCursoOcultoSoAparecemParaAdminEInscritos() throws Exception {
        long courseId = createCourse(admin, 1);
        enroll(student, courseId);
        call(HttpMethod.PATCH, "/courses/" + courseId, admin, Map.of("visivel", false)).andExpect(status().isOk());

        String path = "/courses/" + courseId + "/lessons";
        call(HttpMethod.GET, path, null, null).andExpect(status().isNotFound());
        call(HttpMethod.GET, path, createUser(UserRole.STUDENT), null).andExpect(status().isNotFound());
        call(HttpMethod.GET, path, student, null).andExpect(status().isOk());
        call(HttpMethod.GET, path, admin, null).andExpect(status().isOk());
    }

    @Test
    void excluirAulaApagaOProgressoDela() throws Exception {
        long courseId = createCourse(admin, 2);
        long enrollmentId = enroll(student, courseId);
        JsonNode lessons = course(student, courseId).get("aulas");
        long deletedId = lessons.get(0).get("id").asLong();
        long keptId = lessons.get(1).get("id").asLong();
        completeLesson(student, enrollmentId, deletedId);
        reportWatchTime(student, enrollmentId, keptId, 0);

        call(HttpMethod.DELETE, "/courses/" + courseId + "/lessons/" + deletedId, admin, null)
                .andExpect(status().isNoContent());

        JsonNode updated = course(student, courseId);
        assertEquals(1, updated.get("aulas").size());
        assertEquals(keptId, updated.get("aulas").get(0).get("id").asLong());
        assertEquals(1, updated.get("aulas").get(0).get("ordemAula").asInt());
        assertEquals(0, updated.get("inscricaoInfo").get("aulasConcluidas").asInt());
        assertEquals(1, updated.get("inscricaoInfo").get("totalAulas").asInt());
        assertEquals(1, count("progresso_aula", enrollmentId));
    }

    private Integer count(String table, long enrollmentId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE inscricao_id = ?",
                Integer.class, enrollmentId);
    }

    private <T> List<T> runTogether(Callable<T> task) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
            List<T> results = new ArrayList<>();
            for (Future<T> future : executor.invokeAll(Collections.nCopies(5, task))) {
                results.add(future.get());
            }
            return results;
        }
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
                createUser(UserRole.STUDENT), done).andExpect(status().isForbidden());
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
