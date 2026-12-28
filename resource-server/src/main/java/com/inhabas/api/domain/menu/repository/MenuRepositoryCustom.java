package com.inhabas.api.domain.menu.repository;

import java.util.Optional;

import com.inhabas.api.domain.menu.domain.Menu;
import com.inhabas.api.domain.menu.domain.valueObject.MenuId;

public interface MenuRepositoryCustom {
  Optional<Menu> findById(MenuId menuId);
}
