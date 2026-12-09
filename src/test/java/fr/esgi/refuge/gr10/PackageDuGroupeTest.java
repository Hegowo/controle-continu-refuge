package fr.esgi.refuge.gr10;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * Test fourni : ne pas modifier.
 * Rouge tant que le package n'a pas été renommé avec le numéro du groupe (fr.esgi.refuge.gr7, fr.esgi.refuge.gr12...).
 */
@AnalyzeClasses(packages = "fr.esgi.refuge", importOptions = ImportOption.DoNotIncludeTests.class)
class PackageDuGroupeTest {

    @ArchTest
    static final ArchRule le_package_porte_le_numero_du_groupe = classes()
            .should().haveNameMatching("fr\\.esgi\\.refuge\\.gr\\d+\\..+")
            .as("Les classes doivent être dans le package fr.esgi.refuge.gr<GROUPE>, <GROUPE> étant le numéro du groupe");
}
