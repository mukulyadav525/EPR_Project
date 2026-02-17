package edu.univ.erp.api.catalog;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.CatalogService;

import java.util.List;

public class CatalogApi {

    private final CatalogService catalogService = new CatalogService();

    public ApiResponse<List<Section>> listSections() {
        try {
            List<Section> sections = catalogService.listAllSectionsWithDetails();
            return ApiResponse.ok(sections);
        } catch (Exception e) {
            return ApiResponse.fail("Failed to load catalog: " + e.getMessage());
        }
    }
}
