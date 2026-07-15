package br.com.fiap.restaurantes;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import org.springframework.transaction.annotation.Transactional;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "br.com.fiap.restaurantes", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

	@ArchTest
	static final ArchRule dominioNaoDependeDeFramework = noClasses()
			.that().resideInAPackage("..domain..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("org.springframework..", "jakarta..", "org.hibernate..", "io.jsonwebtoken..")
			.because("o domínio não pode conhecer framework, persistência nem segurança (Spring Security/JWT)");

	@ArchTest
	static final ArchRule aplicacaoNaoDependeDeFrameworkNemDeInfraestrutura = noClasses()
			.that().resideInAPackage("..application..")
			.should().dependOnClassesThat()
			.resideInAnyPackage("org.springframework..", "jakarta..", "org.hibernate..", "io.jsonwebtoken..",
					"..infrastructure..")
			.because("a aplicação define portas; segurança (Spring Security/JWT) e persistência vivem na infraestrutura");

	@ArchTest
	static final ArchRule direcaoDeDependenciaDasCamadas = layeredArchitecture()
			.consideringOnlyDependenciesInLayers()
			.layer("Dominio").definedBy("..domain..")
			.layer("Aplicacao").definedBy("..application..")
			.layer("Infraestrutura").definedBy("..infrastructure..")
			.whereLayer("Infraestrutura").mayNotBeAccessedByAnyLayer()
			.whereLayer("Aplicacao").mayOnlyBeAccessedByLayers("Infraestrutura")
			.whereLayer("Dominio").mayOnlyBeAccessedByLayers("Aplicacao", "Infraestrutura");

	@ArchTest
	static final ArchRule webNaoDependeDePersistencia = noClasses()
			.that().resideInAPackage("..infrastructure.web..")
			.should().dependOnClassesThat()
			.resideInAPackage("..infrastructure.persistence..")
			.because("a camada web fala com as portas de entrada, nunca com a persistência");

	@ArchTest
	static final ArchRule casosDeUsoSoAcessadosViaPortaDeEntrada = noClasses()
			.that().resideOutsideOfPackages("..application.service..", "..infrastructure.config..")
			.should().dependOnClassesThat()
			.resideInAPackage("..application.service..")
			.because("fora da configuração (que faz o wiring), todos dependem das portas de entrada, "
					+ "nunca das implementações de caso de uso");

	@ArchTest
	static final ArchRule adaptersDePersistenciaNaoDemarcamTransacao = noClasses()
			.that().resideInAPackage("..infrastructure.persistence..")
			.should().beAnnotatedWith(Transactional.class)
			.orShould().beAnnotatedWith("jakarta.transaction.Transactional")
			.because("a fronteira transacional pertence ao caso de uso (TransactionalUseCaseDecorator)");

	@ArchTest
	static final ArchRule metodosDePersistenciaNaoDemarcamTransacao = noMethods()
			.that().areDeclaredInClassesThat().resideInAPackage("..infrastructure.persistence..")
			.should().beAnnotatedWith(Transactional.class)
			.orShould().beAnnotatedWith("jakarta.transaction.Transactional")
			.because("a fronteira transacional pertence ao caso de uso (TransactionalUseCaseDecorator)");
}
