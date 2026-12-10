package com.deliveryapp.backend.common.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalEmailNotifier {

    private final EmailService emailService;

    public void notifyAfterCommit(
            String recipient,
            String name,
            String requestType,
            String requestName,
            boolean approved
    ) {

        Runnable sendEmail = () -> {
            try {
                emailService.sendApprovalResultEmail(
                        recipient,
                        name,
                        requestType,
                        requestName,
                        approved
                );
            } catch (Exception e) {
                log.error(
                        "No se pudo enviar el correo de aprobación a {}",
                        recipient,
                        e
                );
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            sendEmail.run();
                        }
                    }
            );

        } else {
            sendEmail.run();
        }
    }
}