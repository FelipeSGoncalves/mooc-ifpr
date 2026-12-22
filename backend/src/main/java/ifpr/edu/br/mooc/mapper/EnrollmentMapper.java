package ifpr.edu.br.mooc.mapper;

import ifpr.edu.br.mooc.dto.enrollment.CompletedCoursesResDto;
import ifpr.edu.br.mooc.dto.enrollment.EnrollmentDTO;
import ifpr.edu.br.mooc.dto.enrollment.EnrollmentRequestDTO;
import ifpr.edu.br.mooc.dto.enrollment.MyCoursesResDto;
import ifpr.edu.br.mooc.entity.Campus;
import ifpr.edu.br.mooc.entity.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EnrollmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "completed", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "courseId", source = "cursoId")
    Enrollment toEnrollment(EnrollmentRequestDTO dto);

    @Mapping(target = "usuarioId", source = "userId")
    @Mapping(target = "cursoId", source = "courseId")
    @Mapping(target = "concluido", source = "completed")
    @Mapping(target = "concluidoEm", source = "completedAt")
    @Mapping(target = "criadoEm", source = "createdAt")
    EnrollmentDTO toEnrollmentDTO(Enrollment enrollment);

    @Mapping(target = "enrollmentId", source = "id")
    @Mapping(target = "cursoId", source = "course.id")
    @Mapping(target = "nome", source = "course.name")
    @Mapping(target = "nomeProfessor", source = "course.professorName")
    @Mapping(target = "miniatura", source = "course.thumbnail")
    @Mapping(target = "cargaHoraria", source = "course.workload")
    @Mapping(target = "concluido", source = "completed")
    @Mapping(target = "campus", source = "course.campus")
    @Mapping(target = "areaConhecimento.id", source = "course.knowledgeArea.id")
    @Mapping(target = "areaConhecimento.nome", source = "course.knowledgeArea.name")
    MyCoursesResDto toMyCoursesResDto(Enrollment enrollment);

    @Mapping(target = "enrollmentId", source = "enrollment.id")
    @Mapping(target = "cursoId", source = "enrollment.course.id")
    @Mapping(target = "nome", source = "enrollment.course.name")
    @Mapping(target = "minuatura", source = "thumbnailUrl")
    @Mapping(target = "cargaHoraria", source = "enrollment.course.workload")
    @Mapping(target = "statusCertificado", expression = "java(certificateStatus)")
    @Mapping(target = "statusCertificadoDescricao", expression = "java(certificateStatusDescription)")
    @Mapping(target = "soliciftacaoCertificadoId", expression = "java(certificateRequestId)")
    @Mapping(target = "campus", source = "enrollment.course.campus")
    @Mapping(target = "areaConhecimento.id", source = "enrollment.course.knowledgeArea.id")
    @Mapping(target = "areaConhecimento.nome", source = "enrollment.course.knowledgeArea.name")
    CompletedCoursesResDto toCompletedCoursesResDto(
            Enrollment enrollment,
            String certificateStatus,
            String certificateStatusDescription,
            String certificateRequestId,
            String thumbnailUrl
    );

    @Mapping(target = "nome", source = "name")
    MyCoursesResDto.CampusDto toMyCoursesCampus(Campus campus);

    @Mapping(target = "nome", source = "name")
    CompletedCoursesResDto.CampusDto toCompletedCoursesCampus(Campus campus);
}
