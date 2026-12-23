package ifpr.edu.br.mooc.catalogo.service;

import ifpr.edu.br.mooc.catalogo.Campus;
import ifpr.edu.br.mooc.catalogo.dto.CampusReqDto;
import ifpr.edu.br.mooc.catalogo.dto.CampusResDto;
import ifpr.edu.br.mooc.catalogo.exception.DuplicatedCampusNameException;
import ifpr.edu.br.mooc.catalogo.mapper.CampusMapper;
import ifpr.edu.br.mooc.catalogo.repository.CampusRepository;
import ifpr.edu.br.mooc.catalogo.repository.CampusSpecification;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import ifpr.edu.br.mooc.exceptions.base.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CampusService {

    private final CampusRepository repository;
    private final CampusMapper mapper;

    public CampusResDto createCampus(CampusReqDto dto) {
        if (repository.existsByName(dto.name())){
            throw new DuplicatedCampusNameException(dto.name());
        }

        var createdCampus = repository.save(mapper.toCampus(dto));

        return mapper.toCampusResDto(createdCampus);
    }

    public CampusResDto updateCampus(Long id, CampusReqDto dto) {
        Campus campus = repository.findById(id).orElseThrow(
                () -> new NotFoundException("Campi não encontrado!"));

        if (!campus.getName().equals(dto.name()) && repository.existsByName(dto.name()))
            throw new DuplicatedCampusNameException(dto.name());

        campus.setName(dto.name());
        campus.setVisible(dto.visible());

        var updatedCampus = repository.save(campus);
        return mapper.toCampusResDto(updatedCampus);
    }

    public PageResponse<CampusResDto> getCampus(
            CampusSpecification spec,
            Pageable pageable
    ) {
        Page<Campus> knowledgeAreasPage = repository.findAll(spec, pageable);

        return new PageResponse<>(knowledgeAreasPage.map(mapper::toCampusResDto));
    }

}
