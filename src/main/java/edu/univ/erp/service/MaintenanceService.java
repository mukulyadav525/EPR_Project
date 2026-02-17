package edu.univ.erp.service;

import edu.univ.erp.data.SettingsRepository;

public class MaintenanceService {

    private final SettingsRepository settingsRepository = new SettingsRepository();

    public boolean isMaintenanceOn() {
        return settingsRepository.isMaintenanceOn();
    }

    public void setMaintenanceOn(boolean maintenanceEnabled) {
        settingsRepository.setMaintenance(maintenanceEnabled);
    }

    public void setMaintenanceBanner(String bannerMessage) {
        settingsRepository.setMaintenanceBanner(
                bannerMessage != null ? bannerMessage : ""
        );
    }

    public String getMaintenanceBanner() {
        return settingsRepository.getMaintenanceBanner();
    }
}
