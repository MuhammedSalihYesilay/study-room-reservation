package edu.mcbu.srr.domain;

/**
 * SRR-16 / SR-10: which roles may reserve which resource types.
 * <p>
 * Students may reserve study rooms only; academic staff and the administrator may
 * reserve study rooms and laboratories (client feedback 2026-12-03 and 2026-12-08).
 * The check is called before a {@link Reservation} is created, so a rejected
 * request never creates a reservation. {@code Reservation} itself does not know
 * the user or the resource yet.
 */
public final class ResourceAccessRule {

    private ResourceAccessRule() {
    }

    public static void requireAllowed(Role role, ResourceType type) {
        if (!mayReserve(role, type)) {
            throw new IllegalArgumentException("Öğrenciler laboratuvar rezervasyonu yapamaz.");
        }
    }

    /**
     * SRR-47 / UR-1: whether the role may reserve this type. The free-slot list of all rooms
     * shows a user only these resources, and {@link #requireAllowed} rejects the others.
     */
    public static boolean mayReserve(Role role, ResourceType type) {
        return !(role == Role.STUDENT && type == ResourceType.LABORATORY);
    }
}
