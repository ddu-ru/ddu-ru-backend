package com.dduru.gildongmu.survey.exception;

import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.exception.ErrorCode;

public class TravelStyleTagNotFoundException extends BusinessException {
    public TravelStyleTagNotFoundException() {
        super(ErrorCode.TRAVEL_STYLE_TAG_NOT_FOUND);
    }
}
