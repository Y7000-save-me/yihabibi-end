package com.yahabibi.infrastructure.persistence.converter;

import com.yahabibi.domain.account.AccountDeletion;
import com.yahabibi.infrastructure.persistence.dataobject.AccountDeletionDO;

public class AccountDeletionConverter {

    public AccountDeletion toDomain(AccountDeletionDO dataObject) {
        if (dataObject == null) {
            return null;
        }
        return AccountDeletion.restore(
            dataObject.getId(),
            dataObject.getUserId(),
            dataObject.getRequestedAt(),
            dataObject.getScheduledDeleteAt(),
            dataObject.getStatus(),
            dataObject.getCancelledAt()
        );
    }

    public AccountDeletionDO toDataObject(AccountDeletion deletion) {
        if (deletion == null) {
            return null;
        }
        AccountDeletionDO dataObject = new AccountDeletionDO();
        dataObject.setId(deletion.getId());
        dataObject.setUserId(deletion.getUserId());
        dataObject.setRequestedAt(deletion.getRequestedAt());
        dataObject.setScheduledDeleteAt(deletion.getScheduledDeleteAt());
        dataObject.setStatus(deletion.getStatus());
        dataObject.setCancelledAt(deletion.getCancelledAt());
        return dataObject;
    }
}
