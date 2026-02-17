package edu.univ.erp.api.maintenance;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.service.MaintenanceService;

public class MaintenanceApi {

    private final MaintenanceService maintenanceService = new MaintenanceService();

    public ApiResponse<Boolean> isMaintenanceOn() {
        try {
            boolean state = maintenanceService.isMaintenanceOn();
            return ApiResponse.ok(state);
        } catch (Exception e) {
            return ApiResponse.fail("Failed to fetch maintenance state: " + e.getMessage());
        }
    }

    public ApiResponse<Boolean> setMaintenanceMode(boolean on) {
        try {
            maintenanceService.setMaintenanceOn(on);
            return ApiResponse.ok(on);
        } catch (Exception e) {
            return ApiResponse.fail("Failed to set maintenance mode: " + e.getMessage());
        }
    }
}
