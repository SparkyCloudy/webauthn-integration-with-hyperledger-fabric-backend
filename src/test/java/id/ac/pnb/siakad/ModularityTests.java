package id.ac.pnb.siakad;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
// import org.springframework.modulith.docs.Documenter;

class ModularityTests {

  ApplicationModules modules = ApplicationModules.of(SiakadApplication.class);

  @Test
  void verifyModularity() {
    modules.verify();
  }

  @Test
  void createApplicationModules() {
    // modules.forEach(System.out::println);
  }

  // @Test
  // void writeDocumentation() {
  // new Documenter(modules)
  // .writeModulesAsPlantUml()
  // .writeIndividualModulesAsPlantUml();
  // }
}
