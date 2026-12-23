/**
 * Solicitação, assinatura, PDF e verificação de certificados.
 * <p>
 * Nenhum outro pacote usa este módulo: ele reage aos eventos da aprendizagem. Regras em docs/modulos.md.
 */
@ApplicationModule(displayName = "Certificados", allowedDependencies = {"aprendizagem", "catalogo"})
package ifpr.edu.br.mooc.certificados;

import org.springframework.modulith.ApplicationModule;
