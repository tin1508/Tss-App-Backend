package tin.dev.com.tss.identity.dto.request;

import java.util.Set;

public record RoleRequest (String name, String description, Set<String> permissions){
}
