package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.authorization.domain.model.Authorization;

/**
 * Outbound port for persisting authorization aggregates.
 */
public interface SaveAuthorizationPort {

    void save(Authorization authorization);
}
