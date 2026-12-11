package com.dduru.gildongmu.officialtheme.exception;

import com.dduru.gildongmu.admin.officialtheme.controller.AdminOfficialThemeEventController;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.exception.ErrorResponse;
import com.dduru.gildongmu.officialtheme.controller.OfficialThemeEventController;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {OfficialThemeEventController.class, AdminOfficialThemeEventController.class})
public class OfficialThemeInputExceptionHandler {
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> typeMismatch(MethodArgumentTypeMismatchException failure) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.ofField(ErrorCode.INVALID_INPUT_VALUE, failure.getName(), "올바른 형식으로 입력해주세요."));
    }
}
