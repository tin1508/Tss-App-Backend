package tin.dev.com.tss.identity.api;

/** Published after store registration or successful password authentication. */
public record OwnerAccess(String userId) {}
