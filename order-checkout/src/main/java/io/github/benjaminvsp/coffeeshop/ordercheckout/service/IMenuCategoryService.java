package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuCategoryDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.CategoryDTO;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface IMenuCategoryService extends IService<MenuCategoryDO> {

    List<CategoryDTO> listForMenu();

    Map<Long, String> mapCodesByIds(Collection<Long> categoryIds);
}
