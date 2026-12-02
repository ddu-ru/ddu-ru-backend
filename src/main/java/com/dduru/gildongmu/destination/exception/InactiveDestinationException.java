package com.dduru.gildongmu.destination.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class InactiveDestinationException extends BusinessException {
    public InactiveDestinationException() {
        super(ErrorCode.INACTIVE_DESTINATION);
    }
}
