package edu.mcbu.srr.domain;

import java.time.LocalDateTime;

/** SR-12 and SR-13. Exactly 30 minutes of notice is sufficient. */
public final class CancellationRule {

    public void requireAllowed(long requesterId, long ownerId, LocalDateTime start, LocalDateTime now) {
        if (requesterId != ownerId) {
            throw new IllegalArgumentException("Sadece kendi rezervasyonunuzu iptal edebilirsiniz.");
        }
        if (now.isAfter(start.minusMinutes(30))) {
            throw new IllegalArgumentException("İptal için başlangıca en az 30 dakika kalmalıdır.");
        }
    }
}
