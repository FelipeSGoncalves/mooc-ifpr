package ifpr.edu.br.mooc.aprendizagem.controller.impl;

import ifpr.edu.br.mooc.aprendizagem.controller.EnrollmentController;
import ifpr.edu.br.mooc.aprendizagem.dto.EnrollmentDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.EnrollmentRequestDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.LessonProgressResponseDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.MyCoursesResDto;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqLessonProgressDTO;
import ifpr.edu.br.mooc.aprendizagem.dto.ReqWatchTimeDTO;
import ifpr.edu.br.mooc.aprendizagem.repository.MyCourseSpecification;
import ifpr.edu.br.mooc.aprendizagem.service.EnrollmentService;
import ifpr.edu.br.mooc.aprendizagem.service.LessonProgressService;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.security.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enrollments")
@RequiredArgsConstructor
public class EnrollmentControllerImpl implements EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final LessonProgressService lessonProgressService;
    private final CurrentUserService currentUserService;

    @Override
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentDTO> createEnrollment(
            @RequestBody @Valid EnrollmentRequestDTO dto
    ) {
        Long userId = currentUserService.getCurrentUserId();
        var response = enrollmentService.createEnrollment(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-courses")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<PageResponse<MyCoursesResDto>> getMyCourses(
            @RequestParam(value = "nome", required = false) String name,
            @RequestParam(value = "concluido", required = false) Boolean completed,
            @RequestParam(value = "knowledgeAreaId", required = false) Long knowledgeAreaId,
            @RequestParam(value = "campusId", required = false) Long campusId,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "8") Integer size,
            @RequestParam(value = "direction", defaultValue = "asc") String direction
    ) {
        var sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        var pageable = PageRequest.of(page, size, Sort.by(sortDirection, "id"));

        Long userId = currentUserService.getCurrentUserId();
        var spec = new MyCourseSpecification(userId, name, completed, knowledgeAreaId, campusId);

        var response = enrollmentService.getMyCourses(spec, pageable);
        return ResponseEntity.ok(response);
    }

    @Override
    @PostMapping("/{enrollmentId}/lessons/{lessonId}/progress")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LessonProgressResponseDTO> lessonProgress(
            @PathVariable Long enrollmentId,
            @PathVariable Long lessonId,
            @RequestBody ReqLessonProgressDTO dto
    ) {
        var response = lessonProgressService.lessonProgress(enrollmentId, lessonId, dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Override
    @PostMapping("/{enrollmentId}/lessons/{lessonId}/watch-time")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LessonProgressResponseDTO> registerWatchTime(
            @PathVariable Long enrollmentId,
            @PathVariable Long lessonId,
            @RequestBody @Valid ReqWatchTimeDTO dto
    ) {
        return ResponseEntity.ok(lessonProgressService.registerWatchTime(enrollmentId, lessonId, dto));
    }

}
