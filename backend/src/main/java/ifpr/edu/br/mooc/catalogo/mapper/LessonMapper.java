package ifpr.edu.br.mooc.catalogo.mapper;

import ifpr.edu.br.mooc.catalogo.Lesson;
import ifpr.edu.br.mooc.catalogo.dto.LessonCreateReqDto;
import ifpr.edu.br.mooc.catalogo.dto.LessonDetailResDto;
import ifpr.edu.br.mooc.catalogo.dto.LessonListResDto;
import ifpr.edu.br.mooc.catalogo.dto.LessonUpdateReqDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LessonMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "thumbnail", ignore = true)
    @Mapping(target = "lessonOrder", ignore = true)
    @Mapping(target = "courseId", ignore = true)
    @Mapping(target = "title", source = "titulo")
    @Mapping(target = "description", source = "descricao")
    @Mapping(target = "videoUrl", source = "urlVideo")
    @Mapping(target = "durationSeconds", source = "duracaoSegundos")
    Lesson toLesson(LessonCreateReqDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "thumbnail", ignore = true)
    @Mapping(target = "lessonOrder", ignore = true)
    @Mapping(target = "courseId", ignore = true)
    @Mapping(target = "title", source = "titulo")
    @Mapping(target = "description", source = "descricao")
    @Mapping(target = "videoUrl", source = "urlVideo")
    @Mapping(target = "durationSeconds", ignore = true)
    void updateLesson(@MappingTarget Lesson lesson, LessonUpdateReqDto dto);

    @Mapping(target = "cursoId", source = "courseId")
    @Mapping(target = "titulo", source = "title")
    @Mapping(target = "descricao", source = "description")
    @Mapping(target = "urlVideo", source = "videoUrl")
    @Mapping(target = "duracaoSegundos", source = "durationSeconds")
    @Mapping(target = "ordemAula", source = "lessonOrder")
    @Mapping(target = "curso.id", source = "course.id")
    @Mapping(target = "curso.nome", source = "course.name")
    LessonDetailResDto toLessonDetailResDto(Lesson lesson);

    @Mapping(target = "titulo", source = "title")
    @Mapping(target = "ordemAula", source = "lessonOrder")
    LessonListResDto toLessonListResDto(Lesson lesson);
}