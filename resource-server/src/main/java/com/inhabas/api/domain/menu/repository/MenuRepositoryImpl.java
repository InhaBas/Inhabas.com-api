package com.inhabas.api.domain.menu.repository;

import static com.inhabas.api.domain.menu.domain.QMenu.menu;

import java.util.Optional;

import lombok.RequiredArgsConstructor;

import com.inhabas.api.domain.menu.domain.Menu;
import com.inhabas.api.domain.menu.domain.valueObject.MenuId;
import com.querydsl.jpa.impl.JPAQueryFactory;

@RequiredArgsConstructor
public class MenuRepositoryImpl implements MenuRepositoryCustom {

  private final JPAQueryFactory jpaQueryFactory;

  @Override
  public Optional<Menu> findById(MenuId menuId) {
    return Optional.ofNullable(
        jpaQueryFactory
            .selectFrom(menu)
            .where(menu.id.eq(Integer.parseInt(menuId.toString())))
            .fetchOne());
  }
}
