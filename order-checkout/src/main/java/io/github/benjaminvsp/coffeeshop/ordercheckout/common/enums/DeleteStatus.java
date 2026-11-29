package io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeleteStatus {

    NOT_DELETED(0),
    DELETED(1);

    private final Integer value;

    public boolean matches(Integer value) {
        return this.value.equals(value);
    }
}
