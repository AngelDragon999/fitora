package io.github.angeldragon999.gymplatform.system.api;

import io.github.angeldragon999.gymplatform.system.api.dto.ApiInfoResponse;
import io.github.angeldragon999.gymplatform.system.application.ApiInfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ApiInfoController {

    private final ApiInfoService apiInfoService;

    public ApiInfoController(ApiInfoService apiInfoService) {
        this.apiInfoService = apiInfoService;
    }

    @GetMapping("/info")
    public ApiInfoResponse getApiInfo(){
        return apiInfoService.getApplicationInfo();
    }

}