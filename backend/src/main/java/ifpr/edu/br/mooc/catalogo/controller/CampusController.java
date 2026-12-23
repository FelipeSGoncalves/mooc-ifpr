package ifpr.edu.br.mooc.catalogo.controller;

import ifpr.edu.br.mooc.catalogo.dto.CampusReqDto;
import ifpr.edu.br.mooc.catalogo.dto.CampusResDto;
import ifpr.edu.br.mooc.dto.pageable.PageResponse;
import org.springframework.http.ResponseEntity;

public interface CampusController {

    ResponseEntity<CampusResDto> createCampus(
            CampusReqDto dto
    );

    ResponseEntity<CampusResDto> updateCampus(
            Long id,
            CampusReqDto dto
    );

    ResponseEntity<PageResponse<CampusResDto>> getCampus(
            String name,
            Boolean visible,
            Integer page,
            Integer size,
            String direction
    );

}
