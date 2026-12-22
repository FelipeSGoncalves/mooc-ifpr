package ifpr.edu.br.mooc.mapper;

import ifpr.edu.br.mooc.dto.course.*;
import ifpr.edu.br.mooc.entity.Campus;
import ifpr.edu.br.mooc.entity.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Map;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = LessonMapper.class
)
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "knowledgeArea", ignore = true)
    @Mapping(target = "campus", ignore = true)
    @Mapping(target = "thumbnail", ignore = true)
    @Mapping(target = "visible", ignore = true)
    @Mapping(target = "lessons", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "name", source = "nome")
    @Mapping(target = "description", source = "descricao")
    @Mapping(target = "knowledgeAreaId", source = "areaConhecimentoId")
    @Mapping(target = "campusId", source = "campusId")
    @Mapping(target = "professorName", source = "nomeProfessor")
    @Mapping(target = "workload", source = "cargaHoraria")
    Course toCourse(CourseCreateReqDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "knowledgeArea", ignore = true)
    @Mapping(target = "campus", ignore = true)
    @Mapping(target = "thumbnail", ignore = true)
    @Mapping(target = "lessons", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "name", source = "nome")
    @Mapping(target = "description", source = "descricao")
    @Mapping(target = "knowledgeAreaId", source = "areaConhecimentoId")
    @Mapping(target = "campusId", source = "campusId")
    @Mapping(target = "professorName", source = "nomeProfessor")
    @Mapping(target = "workload", source = "cargaHoraria")
    @Mapping(target = "visible", source = "visivel")
    void updateCourse(@MappingTarget Course course, CourseUpdateReqDto dto);

    @Mapping(target = "nome", source = "course.name")
    @Mapping(target = "descricao", source = "course.description")
    @Mapping(target = "nomeProfessor", source = "course.professorName")
    @Mapping(target = "miniatura", source = "thumbnailUrl")
    @Mapping(target = "cargaHoraria", source = "course.workload")
    @Mapping(target = "visivel", source = "course.visible")
    @Mapping(target = "campus", source = "course.campus")
    @Mapping(target = "areaConhecimento.id", source = "course.knowledgeArea.id")
    @Mapping(target = "areaConhecimento.nome", source = "course.knowledgeArea.name")
    @Mapping(target = "criadoEm", source = "course.createdAt")
    @Mapping(target = "editadoEm", source = "course.updatedAt")
    CourseDetailResDto toCourseDetailResDto(Course course, String thumbnailUrl);

    @Mapping(target = "nome", source = "course.name")
    @Mapping(target = "nomeProfessor", source = "course.professorName")
    @Mapping(target = "miniatura", source = "thumbnailUrl")
    @Mapping(target = "visivel", source = "course.visible")
    @Mapping(target = "cargaHoraria", source = "course.workload")
    @Mapping(target = "campus", source = "course.campus")
    @Mapping(target = "areaConhecimento.id", source = "course.knowledgeArea.id")
    @Mapping(target = "areaConhecimento.nome", source = "course.knowledgeArea.name")
    @Mapping(target = "enrollmentId", expression = "java(enrollmentsByCourseId.get(course.getId()))")
    CourseListResDto toCourseListResDto(Course course, Map<Long, Long> enrollmentsByCourseId, String thumbnailUrl);

    @Mapping(target = "nome", source = "course.name")
    @Mapping(target = "descricao", source = "course.description")
    @Mapping(target = "nomeProfessor", source = "course.professorName")
    @Mapping(target = "miniatura", source = "thumbnailUrl")
    @Mapping(target = "cargaHoraria", source = "course.workload")
    @Mapping(target = "visivel", source = "course.visible")
    @Mapping(target = "criadoEm", source = "course.createdAt")
    @Mapping(target = "editadoEm", source = "course.updatedAt")
    @Mapping(target = "campus", source = "course.campus")
    @Mapping(target = "areaConhecimento.id", source = "course.knowledgeArea.id")
    @Mapping(target = "areaConhecimento.nome", source = "course.knowledgeArea.name")
    @Mapping(target = "aulas", source = "lessons")
    @Mapping(target = "inscricaoInfo", source = "enrollmentInfo")
    CourseWithLessonsResDto toCourseWithLessonsResDto(
            Course course,
            List<CourseWithLessonsResDto.LessonListResDto> lessons,
            CourseWithLessonsResDto.InscricaoInfoDto enrollmentInfo,
            String thumbnailUrl
    );

    @Mapping(target = "nome", source = "name")
    CourseDetailResDto.CampusInfo toCourseDetailCampus(Campus campus);

    @Mapping(target = "nome", source = "name")
    CourseListResDto.CampusDto toCourseListCampus(Campus campus);

    @Mapping(target = "nome", source = "name")
    CourseWithLessonsResDto.CampusDto toCourseWithLessonsCampus(Campus campus);
}
