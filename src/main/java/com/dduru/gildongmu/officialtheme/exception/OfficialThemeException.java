package com.dduru.gildongmu.officialtheme.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class OfficialThemeException extends BusinessException {

    public OfficialThemeException(ErrorCode errorCode) {
        super(errorCode);
    }
}
