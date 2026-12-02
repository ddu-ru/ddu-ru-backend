package com.dduru.gildongmu.profile.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class DuplicateBgColorException extends BusinessException {
    public DuplicateBgColorException() {
        super(ErrorCode.DUPLICATE_BG_COLOR);
    }
}
