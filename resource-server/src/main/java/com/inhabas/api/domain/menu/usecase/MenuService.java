package com.inhabas.api.domain.menu.usecase;

import com.inhabas.api.domain.menu.domain.valueObject.MenuId;
import com.inhabas.api.domain.menu.dto.MenuDto;

public interface MenuService {

  MenuDto getMenuInfoById(MenuId menuId);
}
