package id.ac.pnb.siakad.fabric.infrastructure.adapter;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import id.ac.pnb.siakad.fabric.infrastructure.database.FabricCaConfigJpaEntity;
import id.ac.pnb.siakad.fabric.infrastructure.database.FabricCaConfigJpaRepository;
import id.ac.pnb.siakad.shared.application.port.LoggerGateway;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Component
@RequiredArgsConstructor
public class FabricCaConfigYamlSeeder implements ApplicationRunner {

  private final FabricCaConfigJpaRepository caConfigJpaRepository;
  private final LoggerGateway log;

  private static final String CONFIG_FILE_PATH = "config/fabric-ca-configs.yml";
  private volatile long lastModifiedTime = 0;

  @Override
  public void run(ApplicationArguments args) {
    log.info("Checking for Fabric CA YAML configuration file to seed...");
    try {
      reloadConfigurationsIfUpdated(true);
    } catch (Exception e) {
      log.warn(
          "Fabric CA configuration auto-seeding skipped during startup: {}. (The configurations are already seeded in your database).",
          e.getMessage());
    }
  }

  // Polls the configuration file every 10 seconds, starting 10 seconds after boot
  @Scheduled(initialDelay = 10000, fixedDelay = 10000)
  public void pollFileForChanges() {
    try {
      reloadConfigurationsIfUpdated(false);
    } catch (Exception e) {
      log.error("Fabric CA configuration background poll skipped: {}", e.getMessage());
    }
  }

  @Transactional
  public synchronized void reloadConfigurationsIfUpdated(boolean force) {
    File file = new File(CONFIG_FILE_PATH);
    if (!file.exists()) {
      log.warn("Fabric CA configuration file not found at: {}. Skipping seed.", file.getAbsolutePath());
      return;
    }

    long currentModifiedTime = file.lastModified();
    if (!force && currentModifiedTime <= lastModifiedTime) {
      return; // Skip early to avoid unnecessary transaction and lock contention
    }

    log.info("Fabric CA configuration file change detected! Synchronizing database...");

    try (InputStream ios = new FileInputStream(file)) {
      Yaml yaml = new Yaml(new Constructor(FabricCaYamlWrapper.class, new LoaderOptions()));
      FabricCaYamlWrapper wrapper = yaml.load(ios);

      if (wrapper != null && wrapper.getConfigurations() != null) {
        log.info("Synchronizing Fabric CA configurations with database...");

        for (var entry : wrapper.getConfigurations()) {
          upsertConfiguration(entry);
        }
        log.info("Fabric CA database seeding completed successfully.");
      }

      // Update ONLY upon successful transaction completion!
      lastModifiedTime = currentModifiedTime;
    } catch (Exception e) {
      log.error("Failed to parse or reload Fabric CA configurations from YAML: {}", e.getMessage(), e);
      throw new RuntimeException(e);
    }
  }

  private void upsertConfiguration(FabricCaYamlWrapper.YamlConfigEntry entry) {
    caConfigJpaRepository.findByOrganizationId(entry.getOrganizationId())
        .ifPresentOrElse(
            existing -> {
              boolean changed = false;
              if (!entry.getCaUrl().equals(existing.getCaUrl())) {
                existing.setCaUrl(entry.getCaUrl());
                changed = true;
              }
              if (!entry.getCaName().equals(existing.getCaName())) {
                existing.setCaName(entry.getCaName());
                changed = true;
              }
              if (changed) {
                caConfigJpaRepository.save(existing);
                log.info("Updated Fabric CA Configuration for Organization: {}", entry.getOrganizationId());
              }
            },
            () -> {
              FabricCaConfigJpaEntity entity = new FabricCaConfigJpaEntity();
              entity.setOrganizationId(entry.getOrganizationId());
              entity.setCaUrl(entry.getCaUrl());
              entity.setCaName(entry.getCaName());
              caConfigJpaRepository.save(entity);
              log.info("Seeded new Fabric CA Configuration for Organization: {}", entry.getOrganizationId());
            });
  }

  // --- Dynamic YAML Parsing DTO wrapper ---

  @Getter
  @Setter
  public static class FabricCaYamlWrapper {
    private List<YamlConfigEntry> configurations;

    @Getter
    @Setter
    public static class YamlConfigEntry {
      private String organizationId;
      private String caUrl;
      private String caName;
    }
  }
}
