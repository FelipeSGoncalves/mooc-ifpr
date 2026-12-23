package ifpr.edu.br.mooc.aprendizagem.service;

import ifpr.edu.br.mooc.aprendizagem.repository.LessonProgressRepository;
import ifpr.edu.br.mooc.catalogo.LessonDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class LessonDeletedListener {

    private final LessonProgressRepository lessonProgressRepository;

    /**
     * Roda na mesma transação da exclusão: o banco não deixa excluir uma aula que ainda tem progresso.
     */
    @EventListener
    void deleteProgress(LessonDeletedEvent event) {
        lessonProgressRepository.deleteByLessonId(event.lessonId());
    }
}
