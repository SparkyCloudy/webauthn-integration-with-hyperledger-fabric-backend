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
    var existingOpt = caConfigJpaRepository.findByOrganizationId(entry.getOrganizationId());

    FabricCaConfigJpaEntity entity;
    boolean hasChanged = false;

    if (existingOpt.isPresent()) {
      entity = existingOpt.get();

      // Dirty checking: Only update and save if the properties have actually changed
      // in the YAML file
      if (!isEqual(entity.getCaUrl(), entry.getCaUrl()) ||
          !isEqual(entity.getCaName(), entry.getCaName()) ||
          !isEqual(entity.getRegistrarId(), entry.getRegistrarId()) ||
          !isEqual(entity.getRegistrarSecretEncrypted(), entry.getRegistrarSecretEncrypted())) {

        entity.setCaUrl(entry.getCaUrl());
        entity.setCaName(entry.getCaName());
        entity.setRegistrarId(entry.getRegistrarId());
        entity.setRegistrarSecretEncrypted(entry.getRegistrarSecretEncrypted());
        hasChanged = true;
        log.info("Updating existing Fabric CA Configuration for Organization: {}", entry.getOrganizationId());
      }
    } else {
      entity = new FabricCaConfigJpaEntity();
      // Do NOT assign the id manually: the entity uses @UuidGenerator (an
      // insert-time generator). Pre-setting the id makes Spring Data's
      // save() treat the entity as existing and issue an UPDATE (merge)
      // instead of an INSERT (persist), which fails with an
      // ObjectOptimisticLockingFailureException ("Row was already updated or
      // deleted") because the row does not exist yet.
      entity.setOrganizationId(entry.getOrganizationId());
      entity.setCaUrl(entry.getCaUrl());
      entity.setCaName(entry.getCaName());
      entity.setRegistrarId(entry.getRegistrarId());
      entity.setRegistrarSecretEncrypted(entry.getRegistrarSecretEncrypted());
      hasChanged = true;
      log.info("Seeding new Fabric CA Configuration for Organization: {}", entry.getOrganizationId());
    }

    if (hasChanged) {
      caConfigJpaRepository.save(entity);
    }
  }

  private boolean isEqual(String s1, String s2) {
    if (s1 == null && s2 == null)
      return true;
    if (s1 == null || s2 == null)
      return false;
    return s1.equals(s2);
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
      private String registrarId;
      private String registrarSecretEncrypted;
    }
  }
}
