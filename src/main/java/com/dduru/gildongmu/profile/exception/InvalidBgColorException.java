package com.dduru.gildongmu.profile.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class InvalidBgColorException extends BusinessException {
    public InvalidBgColorException() {
        super(ErrorCode.INVALID_BG_COLOR);
    }
}
