package com.deliveryapp.backend.common.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminDeletionEmailNotifier {

    private final EmailService emailService;

    public void notifyAfterCommit(
            String recipient,
            String name,
            String elementType,
            String elementName
    ) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            emailService.sendAdminDeletionEmail(
                                    recipient,
                                    name,
                                    elementType,
                                    elementName
                            );

                        } catch (Exception e) {

                            // Si falla el envío del email, no revertimos
                            // una eliminación que ya fue confirmada.
                            log.error(
                                    "No se pudo enviar el email de eliminación a {}",
                                    recipient,
                                    e
                            );
                        }
                    }
                }
        );
    }
}