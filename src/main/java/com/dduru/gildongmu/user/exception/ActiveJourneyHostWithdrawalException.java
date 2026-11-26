package com.dduru.gildongmu.user.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class ActiveJourneyHostWithdrawalException extends BusinessException {
    public ActiveJourneyHostWithdrawalException() {
        super(ErrorCode.USER_WITHDRAWAL_ACTIVE_HOST);
    }
}
