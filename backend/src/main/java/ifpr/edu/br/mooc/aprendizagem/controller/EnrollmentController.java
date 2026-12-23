package ifpr.edu.br.mooc.aprendizagem.controller;

import ifpr.edu.br.mooc.aprendizagem.dto.EnrollmentDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.EnrollmentRequestDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.LessonProgressResponseDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.MyCoursesResDto;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqLessonProgressDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqWatchTimeDTO;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import org.springframework.http.ResponseEntity;

public interface EnrollmentController {

    ResponseEntity<EnrollmentDTO> createEnrollment(EnrollmentRequestDTO dto);

    ResponseEntity<PageResponse<MyCoursesResDto>> getMyCourses(
            String name,
            Boolean completed,
            Long knowledgeAreaId,
            Long campusId,
            Integer page,
            Integer size,
            String direction
    );

    ResponseEntity<LessonProgressResponseDTO> lessonProgress(
            Long enrollmentId,
            Long lessonId,
            ReqLessonProgressDTO dto
    );

    ResponseEntity<LessonProgressResponseDTO> registerWatchTime(
            Long enrollmentId,
            Long lessonId,
            ReqWatchTimeDTO dto
    );

}
