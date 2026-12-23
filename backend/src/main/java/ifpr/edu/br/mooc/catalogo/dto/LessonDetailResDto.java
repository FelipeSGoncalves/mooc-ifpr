package ifpr.edu.br.mooc.catalogo.dto;


public record LessonDetailResDto(
        Long id,
        Long cursoId,
        String titulo,
        String descricao,
        String urlVideo,
        Integer duracaoSegundos,
        Integer ordemAula,
        CursoInfo curso
) {
    public record CursoInfo(Long id, String nome) {}
}