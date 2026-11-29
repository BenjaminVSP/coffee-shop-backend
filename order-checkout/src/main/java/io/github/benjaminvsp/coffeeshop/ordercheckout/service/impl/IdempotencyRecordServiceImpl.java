package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.IdempotencyRecordDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.IdempotencyRecordMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IIdempotencyRecordService;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyRecordServiceImpl extends ServiceImpl<IdempotencyRecordMapper, IdempotencyRecordDO>
        implements IIdempotencyRecordService {

    @Override
    public IdempotencyRecordDO getByOperationAndKey(String operation, String idempotencyKey) {
        // Retained records still reserve their keys, regardless of the deletion flag.
        return lambdaQuery()
                .eq(IdempotencyRecordDO::getOperation, operation)
                .eq(IdempotencyRecordDO::getIdempotencyKey, idempotencyKey)
                .one();
    }
}
