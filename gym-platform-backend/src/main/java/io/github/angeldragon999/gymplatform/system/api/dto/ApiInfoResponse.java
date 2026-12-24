package io.github.angeldragon999.gymplatform.system.api.dto;

public record ApiInfoResponse(
        String applicationName,
        String description,
        String version,
        String status
) {

}
