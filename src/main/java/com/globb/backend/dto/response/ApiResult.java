package com.globb.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The portfolio endpoints (`/api/data/portfoliodata/:id`, `/api/portfolio/buy`,
 * `/api/portfolio/sell`) all reply with this exact shape in the original app,
 * and the frontend branches on `data.status` (see markepage.jsx, text.jsx).
 * Null fields are omitted so success/error bodies stay minimal, same as before.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {

    private boolean status;
    private String message;
    private T data;

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(true, null, data);
    }

    public static <T> ApiResult<T> ok(String message) {
        return new ApiResult<>(true, message, null);
    }

    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(false, message, null);
    }
}
