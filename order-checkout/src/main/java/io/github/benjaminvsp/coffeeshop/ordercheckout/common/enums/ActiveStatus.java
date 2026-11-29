package io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActiveStatus {

    INACTIVE(0),
    ACTIVE(1);

    private final Integer value;

    public boolean matches(Integer value) {
        return this.value.equals(value);
    }
}
