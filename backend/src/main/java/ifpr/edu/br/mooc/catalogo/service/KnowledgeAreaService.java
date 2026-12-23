package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.KnowledgeArea;
import ifpr.edu.br.mooc.catalogo.dto.KnowledgeAreaReqDto;
import ifpr.edu.br.mooc.catalogo.dto.KnowledgeAreaResDto;
import ifpr.edu.br.mooc.catalogo.exception.DuplicatedKnowledgeAreaNameException;
import ifpr.edu.br.mooc.catalogo.mapper.KnowledgeAreaMapper;
import ifpr.edu.br.mooc.catalogo.repository.KnowledgeAreaRepository;
import ifpr.edu.br.mooc.catalogo.repository.KnowledgeAreaSpecification;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class KnowledgeAreaService {

    private final KnowledgeAreaRepository repository;
    private final KnowledgeAreaMapper mapper;

    public KnowledgeAreaResDto createKnowledgeArea(KnowledgeAreaReqDto dto) {
        if (repository.existsByName(dto.name())){
            throw new DuplicatedKnowledgeAreaNameException(dto.name());
        }

        var createdKnowledgeArea = repository.save(mapper.toKnowledgeArea(dto));

        return mapper.toKnowledgeAreaResDto(createdKnowledgeArea);
    }

    public KnowledgeAreaResDto updateKnowledgeArea(Long id, KnowledgeAreaReqDto dto) {
        KnowledgeArea knowledgeArea = repository.findById(id).orElseThrow(
                () -> new NotFoundException("Área de conhecimento não encontrada!"));

        if (!knowledgeArea.getName().equals(dto.name()) && repository.existsByName(dto.name())){
            throw new DuplicatedKnowledgeAreaNameException(dto.name());
        }

        knowledgeArea.setName(dto.name());
        knowledgeArea.setVisible(dto.visible());

        var updatedKnowledgeArea = repository.save(knowledgeArea);

        return mapper.toKnowledgeAreaResDto(updatedKnowledgeArea);
    }

    public PageResponse<KnowledgeAreaResDto> getKnowledgeAreas(
            KnowledgeAreaSpecification spec,
            Pageable pageable
    ) {
        Page<KnowledgeArea> knowledgeAreasPage = repository.findAll(spec, pageable);

        // Converte cada entidade para DTO
        return new PageResponse<>(knowledgeAreasPage.map(mapper::toKnowledgeAreaResDto));
    }


}
