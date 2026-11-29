package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.IdempotencyRecordDO;

public interface IIdempotencyRecordService extends IService<IdempotencyRecordDO> {

    IdempotencyRecordDO getByOperationAndKey(String operation, String idempotencyKey);
}
