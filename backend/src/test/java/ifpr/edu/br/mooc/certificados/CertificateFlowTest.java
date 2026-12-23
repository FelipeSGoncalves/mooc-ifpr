package ifpr.edu.br.mooc.certificados;

import tools.jackson.databind.JsonNode;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;
import ifpr.edu.br.mooc.IntegrationTest;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import ifpr.edu.br.mooc.certificados.service.PdfGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.ResultActions;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CertificateFlowTest extends IntegrationTest {

    @Autowired
    private PdfGeneratorService pdfGeneratorService;

    private User admin;
    private User student;
    private long enrollmentId;
    private long lessonId;

    @BeforeEach
    void setUp() throws Exception {
        admin = createUser(UserRole.ADMIN);
        student = createUser(UserRole.STUDENT);
        long courseId = createCourse(admin, 1);
        enrollmentId = enroll(student, courseId);
        lessonId = course(student, courseId).get("aulas").get(0).get("id").asLong();
        setAutoApprove(false);
    }

    @Test
    void certificadoExigeConclusaoEAprovacao() throws Exception {
        generate(student).andExpect(status().isBadRequest());

        completeLesson(student, enrollmentId, lessonId);
        generate(student).andExpect(status().isBadRequest());

        updateRequest("aprovado", null);
        generate(student)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        generate(createUser(UserRole.STUDENT)).andExpect(status().isForbidden());
    }

    @Test
    void solicitacaoReprovadaNaoGeraCertificado() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("reprovado", "Dados incorretos");

        generate(student).andExpect(status().isBadRequest());
    }

    @Test
    void aprovacaoAutomaticaLiberaOCertificado() throws Exception {
        setAutoApprove(true);
        completeLesson(student, enrollmentId, lessonId);

        generate(student).andExpect(status().isOk());
    }

    @Test
    void aprovacaoAutomaticaFicaNoBancoEAprovaPendentes() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        generate(student).andExpect(status().isBadRequest());

        setAutoApprove(true);
        generate(student).andExpect(status().isOk());
        assertEquals(Boolean.TRUE,
                jdbc.queryForObject("SELECT aprovacao_automatica FROM configuracao_certificado", Boolean.class));
    }

    @Test
    void verificacaoAceitaOriginalERecusaAlterado() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);
        byte[] pdf = generate(student).andReturn().getResponse().getContentAsByteArray();
        String code = readInfo(pdf, "CertificateId");

        call(HttpMethod.GET, "/certificates/validate/code/" + code, null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.studentName").value(student.getFullName()))
                .andExpect(jsonPath("$.studentCpf").value(maskedCpf()));
        call(HttpMethod.GET, "/certificates/validate/code/nao-existe", null, null)
                .andExpect(jsonPath("$.isValid").value(false));

        validatePdf(pdf).andExpect(jsonPath("$.isValid").value(true));
        validatePdf(withInfo(pdf, "StudentName", "Outra Pessoa")).andExpect(jsonPath("$.isValid").value(false));
        validatePdf(withInfo(pdf, "Signature", "YXNzaW5hdHVyYSBmYWxzYQ==")).andExpect(jsonPath("$.isValid").value(false));
    }

    @Test
    void baixarDeNovoMantemOMesmoCodigo() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);

        String first = readInfo(generate(student).andReturn().getResponse().getContentAsByteArray(), "CertificateId");
        String second = readInfo(generate(student).andReturn().getResponse().getContentAsByteArray(), "CertificateId");

        assertEquals(first, second);
    }

    @Test
    void certificadoMostraAMarcaConfigurada() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);

        byte[] pdf = generate(student).andReturn().getResponse().getContentAsByteArray();

        try (PdfDocument document = new PdfDocument(new PdfReader(new ByteArrayInputStream(pdf)))) {
            String text = PdfTextExtractor.getTextFromPage(document.getFirstPage());
            assertTrue(text.contains("GRALLIA - PLATAFORMA DE CURSOS ONLINE GRATUITOS"), text);
            assertFalse(text.contains("IFPR"), text);
            assertEquals("Grallia", document.getDocumentInfo().getAuthor());
        }
    }

    @Test
    void certificadoSemCampusPassaNasDuasVerificacoes() throws Exception {
        jdbc.update("UPDATE curso SET campus_id = NULL WHERE id = (SELECT curso_id FROM inscricao WHERE id = ?)",
                enrollmentId);
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);

        byte[] pdf = generate(student).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();

        try (PdfDocument document = new PdfDocument(new PdfReader(new ByteArrayInputStream(pdf)))) {
            String text = PdfTextExtractor.getTextFromPage(document.getFirstPage());
            assertFalse(text.contains("CAMPUS"), text);
            assertFalse(text.toLowerCase().contains("null"), text);
        }
        validatePdf(pdf).andExpect(jsonPath("$.isValid").value(true)).andExpect(jsonPath("$.campusName").doesNotExist());
        validatePdf(withInfo(pdf, "CampusName", "Campus falso")).andExpect(jsonPath("$.isValid").value(false));
        call(HttpMethod.GET, "/certificates/validate/code/" + readInfo(pdf, "CertificateId"), null, null)
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.campusName").doesNotExist());
        for (String path : new String[]{"/enrollments/my-courses", "/enrollments/courses-with-certificate-status"}) {
            call(HttpMethod.GET, path, student, null).andExpect(status().isOk());
        }
    }

    @Test
    void tirarOCampusNaoInvalidaCertificadoJaEmitido() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);
        byte[] oldPdf = generate(student).andReturn().getResponse().getContentAsByteArray();

        jdbc.update("UPDATE curso SET campus_id = NULL WHERE id = (SELECT curso_id FROM inscricao WHERE id = ?)",
                enrollmentId);
        generate(student).andExpect(status().isOk());

        validatePdf(oldPdf).andExpect(jsonPath("$.isValid").value(true));
        call(HttpMethod.GET, "/certificates/validate/code/" + readInfo(oldPdf, "CertificateId"), null, null)
                .andExpect(jsonPath("$.isValid").value(true));
    }

    @Test
    void trocarAMarcaNaoInvalidaCertificadoJaEmitido() throws Exception {
        completeLesson(student, enrollmentId, lessonId);
        updateRequest("aprovado", null);

        byte[] oldPdf;
        Object currentName = ReflectionTestUtils.getField(pdfGeneratorService, "brandName");
        ReflectionTestUtils.setField(pdfGeneratorService, "brandName", "Marca antiga");
        try {
            oldPdf = generate(student).andReturn().getResponse().getContentAsByteArray();
        } finally {
            ReflectionTestUtils.setField(pdfGeneratorService, "brandName", currentName);
        }
        byte[] newPdf = generate(student).andReturn().getResponse().getContentAsByteArray();

        validatePdf(oldPdf).andExpect(jsonPath("$.isValid").value(true));
        assertEquals(readInfo(oldPdf, "CertificateId"), readInfo(newPdf, "CertificateId"));
        assertEquals(readInfo(oldPdf, "Signature"), readInfo(newPdf, "Signature"));
    }

    @Test
    void cursosConcluidosMostramEFiltramOStatusDoCertificado() throws Exception {
        assertEquals(0, completedCourses("").size());

        completeLesson(student, enrollmentId, lessonId);
        JsonNode course = completedCourses("").get(0);
        assertEquals(enrollmentId, course.get("enrollmentId").asLong());
        assertEquals("Curso de teste", course.get("nome").asText());
        assertEquals(jdbc.queryForObject("SELECT nome FROM campus WHERE id = 1", String.class),
                course.get("campus").get("nome").asText());
        assertEquals(jdbc.queryForObject("SELECT nome FROM area_conhecimento WHERE id = 1", String.class),
                course.get("areaConhecimento").get("nome").asText());
        assertEquals("analise", course.get("statusCertificado").asText());
        assertEquals("Em Análise", course.get("statusCertificadoDescricao").asText());
        assertFalse(course.get("soliciftacaoCertificadoId").isNull());
        assertEquals(1, completedCourses("?status=analise").size());
        assertEquals(0, completedCourses("?status=aprovado").size());

        updateRequest("aprovado", null);
        assertEquals(0, completedCourses("?status=analise").size());
        assertEquals("aprovado", completedCourses("?status=aprovado").get(0).get("statusCertificado").asText());

        call(HttpMethod.GET, "/enrollments/courses-with-certificate-status?status=outro", student, null)
                .andExpect(status().isBadRequest());
        call(HttpMethod.GET, "/enrollments/courses-with-certificate-status", admin, null)
                .andExpect(status().isForbidden());
    }

    @Test
    void falhaAoAbrirASolicitacaoDesfazAConclusao() throws Exception {
        jdbc.update("INSERT INTO solicitacao_certificado (id, inscricao_id, status) VALUES (?, ?, 'analise')",
                UUID.randomUUID().toString(), enrollmentId);
        reportWatchTime(student, enrollmentId, lessonId, 0);
        letTimePass(enrollmentId, lessonId, LESSON_SECONDS);

        call(HttpMethod.POST, "/enrollments/" + enrollmentId + "/lessons/" + lessonId + "/watch-time",
                student, Map.of("segundosAssistidos", LESSON_SECONDS)).andExpect(status().isConflict());

        assertEquals(Boolean.FALSE,
                jdbc.queryForObject("SELECT concluido FROM inscricao WHERE id = ?", Boolean.class, enrollmentId));
    }

    private JsonNode completedCourses(String query) throws Exception {
        return json(call(HttpMethod.GET, "/enrollments/courses-with-certificate-status" + query, student, null)
                .andExpect(status().isOk())).get("conteudo");
    }

    private ResultActions generate(User user) throws Exception {
        return call(HttpMethod.POST, "/certificates/generate", user, Map.of("enrollmentId", enrollmentId));
    }

    private void setAutoApprove(boolean enabled) throws Exception {
        call(HttpMethod.PATCH, "/admin/auto-approve", admin, Map.of("enabled", enabled)).andExpect(status().isOk());
    }

    private void updateRequest(String newStatus, String reason) throws Exception {
        JsonNode requests = json(call(HttpMethod.GET, "/certificate-requests?size=100", admin, null)
                .andExpect(status().isOk())).get("conteudo");
        for (JsonNode request : requests) {
            if (request.get("enrollmentId").asLong() == enrollmentId) {
                Map<String, String> body = reason == null
                        ? Map.of("status", newStatus)
                        : Map.of("status", newStatus, "motivoReprovacao", reason);
                call(HttpMethod.PATCH, "/certificate-requests/" + request.get("id").asText(), admin, body)
                        .andExpect(status().isOk());
                return;
            }
        }
        throw new AssertionError("A conclusão do curso deveria ter criado a solicitação de certificado");
    }

    private ResultActions validatePdf(byte[] pdf) throws Exception {
        return mockMvc.perform(multipart("/certificates/validate/pdf")
                        .file(new MockMultipartFile("file", "certificado.pdf", MediaType.APPLICATION_PDF_VALUE, pdf)))
                .andExpect(status().isOk());
    }

    private String readInfo(byte[] pdf, String key) throws Exception {
        try (PdfDocument document = new PdfDocument(new PdfReader(new ByteArrayInputStream(pdf)))) {
            return document.getDocumentInfo().getMoreInfo(key);
        }
    }

    private byte[] withInfo(byte[] pdf, String key, String value) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PdfDocument document = new PdfDocument(
                new PdfReader(new ByteArrayInputStream(pdf)), new PdfWriter(output))) {
            document.getDocumentInfo().setMoreInfo(key, value);
        }
        return output.toByteArray();
    }

    private String maskedCpf() {
        String cpf = student.getCpf();
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }
}
