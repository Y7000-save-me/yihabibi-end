package com.yahabibi.domain.account;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class AccountDeletion {

    private Long id;
    private Long userId;
    private LocalDateTime requestedAt;
    private LocalDateTime scheduledDeleteAt;
    private String status;
    private LocalDateTime cancelledAt;

    private AccountDeletion() {
    }

    public static AccountDeletion request(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required");
        }
        LocalDateTime now = LocalDateTime.now();
        AccountDeletion deletion = new AccountDeletion();
        deletion.userId = userId;
        deletion.requestedAt = now;
        deletion.scheduledDeleteAt = now.plusDays(30);
        deletion.status = "pending";
        return deletion;
    }

    public static AccountDeletion restore(Long id, Long userId, LocalDateTime requestedAt,
                                          LocalDateTime scheduledDeleteAt, String status,
                                          LocalDateTime cancelledAt) {
        AccountDeletion deletion = new AccountDeletion();
        deletion.id = id;
        deletion.userId = userId;
        deletion.requestedAt = requestedAt;
        deletion.scheduledDeleteAt = scheduledDeleteAt;
        deletion.status = status == null || status.isBlank() ? "pending" : status;
        deletion.cancelledAt = cancelledAt;
        return deletion;
    }

    public boolean isPending() {
        return "pending".equals(status);
    }

    public void cancel() {
        if (!isPending()) {
            return;
        }
        this.status = "cancelled";
        this.cancelledAt = LocalDateTime.now();
    }

    public void execute() {
        if (!isPending()) {
            return;
        }
        this.status = "executed";
    }
}
