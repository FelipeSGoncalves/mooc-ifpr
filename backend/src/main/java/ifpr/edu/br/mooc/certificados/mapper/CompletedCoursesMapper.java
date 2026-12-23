package ifpr.edu.br.mooc.certificados.mapper;

import ifpr.edu.br.mooc.aprendizagem.Enrollment;
import ifpr.edu.br.mooc.catalogo.Campus;
import ifpr.edu.br.mooc.certificados.dto.CompletedCoursesResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CompletedCoursesMapper {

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
    CompletedCoursesResDto.CampusDto toCompletedCoursesCampus(Campus campus);
}
