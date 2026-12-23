package ifpr.edu.br.mooc;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

import java.util.Set;
import java.util.stream.Collectors;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Falha se um módulo acessar o que não deve. Regras em docs/modulos.md.
 */
class ModulesTest {

    private static final String[] MODULES = {
            "..mooc.catalogo..", "..mooc.aprendizagem..", "..mooc.certificados.."
    };

    @Test
    void modulosRespeitamOsLimites() {
        ApplicationModules modules = ApplicationModules.of(MoocApplication.class);

        assertEquals(Set.of("Catálogo", "Aprendizagem", "Certificados"),
                modules.stream().map(ApplicationModule::getDisplayName).collect(Collectors.toSet()));
        modules.verify();
    }

    /**
     * O Modulith não olha o código que ainda não virou módulo, então esta regra cobre esse lado.
     */
    @Test
    void codigoSemModuloNaoUsaOsModulos() {
        noClasses().that().resideOutsideOfPackages(MODULES)
                .should().dependOnClassesThat().resideInAnyPackage(MODULES)
                .check(new ClassFileImporter()
                        .withImportOption(new ImportOption.DoNotIncludeTests())
                        .importPackages("ifpr.edu.br.mooc"));
    }
}
