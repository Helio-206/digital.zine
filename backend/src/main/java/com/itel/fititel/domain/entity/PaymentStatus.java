package com.itel.fititel.domain.entity;

/** States persisted in {@code pagamento.status}; only PAGO grants content access. */
public enum PaymentStatus {
    PENDENTE,
    PROCESSANDO,
    PAGO,
    REJEITADO,
    EXPIRADO
}
