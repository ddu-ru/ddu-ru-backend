package com.dduru.gildongmu.profile.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class InvalidBgColorOrderException extends BusinessException {
    public InvalidBgColorOrderException() {
        super(ErrorCode.INVALID_BG_COLOR_ORDER);
    }
}
