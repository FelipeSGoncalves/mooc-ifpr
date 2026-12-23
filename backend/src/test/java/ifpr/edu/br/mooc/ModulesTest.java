package ifpr.edu.br.mooc;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Falha se um módulo acessar o que não deve. Regras em docs/modulos.md.
 */
class ModulesTest {

    @Test
    void modulosRespeitamOsLimites() {
        ApplicationModules modules = ApplicationModules.of(MoocApplication.class);

        assertEquals(List.of("Certificados"), modules.stream().map(ApplicationModule::getDisplayName).toList());
        modules.verify();
    }

    /**
     * O Modulith não olha o código que ainda não virou módulo, então esta regra cobre esse lado.
     */
    @Test
    void ninguemDependeDeCertificados() {
        noClasses().that().resideOutsideOfPackage("..mooc.certificados..")
                .should().dependOnClassesThat().resideInAPackage("..mooc.certificados..")
                .check(new ClassFileImporter()
                        .withImportOption(new ImportOption.DoNotIncludeTests())
                        .importPackages("ifpr.edu.br.mooc"));
    }
}
