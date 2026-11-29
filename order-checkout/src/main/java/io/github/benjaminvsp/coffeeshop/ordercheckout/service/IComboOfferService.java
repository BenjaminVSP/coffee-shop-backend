package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.ComboOfferDTO;
import java.util.Collection;
import java.util.List;

public interface IComboOfferService extends IService<ComboOfferDO> {

    List<ComboOfferDTO> listForMenu();

    List<ComboOfferDO> listForOrder(Collection<Long> itemIds);
}
