package net.ossama.smartplatformeteacher.scheduler;


import net.ossama.smartplatformeteacher.service.HalApiService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DataSyncScheduler {
    /*
    private final HalApiService halApiService;

    public DataSyncScheduler(HalApiService halApiService) {
        this.halApiService = halApiService;
    }

    @Scheduled(cron = "0 0 * * * ?") // Toutes les heures
    public void syncHalData() {
        String data = halApiService.fetchPublications("query=recent");
        System.out.println("Fetched HAL data: " + data);
    }*/
}