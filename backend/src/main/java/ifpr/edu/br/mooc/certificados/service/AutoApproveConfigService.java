package ifpr.edu.br.mooc.certificados.service;

import ifpr.edu.br.mooc.certificados.dto.AutoApproveResponseDto;
import ifpr.edu.br.mooc.certificados.dto.AutoApproveUpdateDto;
import ifpr.edu.br.mooc.certificados.entity.CertificateSettings;
import ifpr.edu.br.mooc.certificados.repository.CertificateSettingsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
public class AutoApproveConfigService {

    private final CertificateSettingsRepository settingsRepository;
    private final CertificateRequestService certificateRequestService;

    public AutoApproveConfigService(
            CertificateSettingsRepository settingsRepository,
            @Lazy CertificateRequestService certificateRequestService
    ) {
        this.settingsRepository = settingsRepository;
        this.certificateRequestService = certificateRequestService;
    }

    /**
     * Verifica se o modo de aprovação automática está ativo
     */
    @Transactional(readOnly = true)
    public boolean isAutoApproveEnabled() {
        return getSettings().isAutoApprove();
    }

    /**
     * Atualiza o status do modo de aprovação automática
     */
    @Transactional
    public AutoApproveResponseDto updateAutoApproveStatus(AutoApproveUpdateDto dto) {
        CertificateSettings settings = getSettings();
        boolean wasEnabled = settings.isAutoApprove();
        settings.setAutoApprove(dto.enabled());

        if (dto.enabled() && !wasEnabled) {
            settings.setEnabledAt(LocalDateTime.now());
            log.info("Modo de aprovação automática ATIVADO");

            // Aprova automaticamente todas as solicitações pendentes
            certificateRequestService.autoApproveAllPendingRequests();
        } else if (!dto.enabled() && wasEnabled) {
            settings.setDisabledAt(LocalDateTime.now());
            log.info("Modo de aprovação automática DESATIVADO");
        }

        return toDto(settingsRepository.save(settings));
    }

    /**
     * Obtém o status atual do modo de aprovação automática
     */
    @Transactional(readOnly = true)
    public AutoApproveResponseDto getAutoApproveStatus() {
        return toDto(getSettings());
    }

    private CertificateSettings getSettings() {
        return settingsRepository.findById(CertificateSettings.SINGLE_ID)
                .orElseThrow(() -> new IllegalStateException("Configuração de certificados não encontrada"));
    }

    private AutoApproveResponseDto toDto(CertificateSettings settings) {
        return new AutoApproveResponseDto(
                settings.isAutoApprove(),
                settings.getEnabledAt(),
                settings.getDisabledAt()
        );
    }
}
