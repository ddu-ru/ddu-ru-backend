package com.dduru.gildongmu.destination.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class DuplicateDestinationException extends BusinessException {
    public DuplicateDestinationException() {
        super(ErrorCode.DUPLICATE_DESTINATION);
    }
}
