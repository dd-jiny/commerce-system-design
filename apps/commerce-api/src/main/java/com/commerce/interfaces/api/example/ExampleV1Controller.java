package com.commerce.interfaces.api.example;

import com.commerce.application.example.ExampleFacade;
import com.commerce.application.example.ExampleInfo;
import com.commerce.interfaces.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/examples")
public class ExampleV1Controller implements ExampleV1ApiSpec {

    private final ExampleFacade exampleFacade;

    @GetMapping("/{exampleId}")
    @Override
    public ApiResponse<ExampleV1Dto.ExampleResponse> getExample(
        @PathVariable(value = "exampleId") Long exampleId
    ) {
        ExampleInfo info = exampleFacade.getExample(exampleId);
        ExampleV1Dto.ExampleResponse response = ExampleV1Dto.ExampleResponse.from(info);
        return ApiResponse.success(response);
    }
}
