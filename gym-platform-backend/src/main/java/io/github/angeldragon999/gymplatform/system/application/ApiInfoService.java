package io.github.angeldragon999.gymplatform.system.application;

import io.github.angeldragon999.gymplatform.system.api.dto.ApiInfoResponse;
import org.springframework.stereotype.Service;

@Service
public class ApiInfoService {

    public ApiInfoResponse getApplicationInfo() {
        return new ApiInfoResponse(
                "Gym platform",
                "Multi-tenant gym management platform",
                "0.1.0",
                "UP"
        );
    }
}
