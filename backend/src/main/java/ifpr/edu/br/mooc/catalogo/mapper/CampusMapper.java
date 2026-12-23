package ifpr.edu.br.mooc.catalogo.mapper;

import ifpr.edu.br.mooc.catalogo.Campus;
import ifpr.edu.br.mooc.catalogo.dto.CampusReqDto;
import ifpr.edu.br.mooc.catalogo.dto.CampusResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CampusMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Campus toCampus(CampusReqDto dto);

    CampusResDto toCampusResDto(Campus knowledgeArea);
}
