package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuCategoryDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.MenuCategoryMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuCategoryService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.MenuConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.CategoryDTO;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MenuCategoryServiceImpl
        extends ServiceImpl<MenuCategoryMapper, MenuCategoryDO>
        implements IMenuCategoryService {

    private final MenuConverter converter;

    @Override
    public List<CategoryDTO> listForMenu() {
        return lambdaQuery()
                .eq(MenuCategoryDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .orderByAsc(MenuCategoryDO::getId)
                .list().stream()
                .map(converter::toCategoryDTO)
                .toList();
    }

    @Override
    public Map<Long, String> mapCodesByIds(Collection<Long> categoryIds) {
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return lambdaQuery()
                .eq(MenuCategoryDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .in(MenuCategoryDO::getId, categoryIds)
                .list().stream()
                .collect(Collectors.toMap(MenuCategoryDO::getId, MenuCategoryDO::getCode));
    }
}
