package tin.dev.com.tss.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(String code, String message, T result) {
    public ApiResponse {
        if (code == null) code = "SUCCESS";
    }
}
