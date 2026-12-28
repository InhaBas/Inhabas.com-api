package com.inhabas.api.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.inhabas.api.domain.menu.domain.valueObject.MenuId;
import com.inhabas.api.domain.menu.domain.valueObject.MenuType;
import com.inhabas.api.domain.menu.dto.MenuDto;
import com.inhabas.api.domain.menu.usecase.MenuService;
import com.inhabas.testAnnotation.NoSecureWebMvcTest;
import com.inhabas.testSupport.ControllerTestSupport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@NoSecureWebMvcTest(MenuController.class)
public class MenuControllerTest extends ControllerTestSupport {

  @MockitoBean private MenuService menuService;

  @DisplayName("단일 메뉴 정보를 조회한다.")
  @Test
  public void getMenuInfoByIdTest() throws Exception {

    given(menuService.getMenuInfoById(any()))
        .willReturn(new MenuDto(new MenuId(6), 1, "공지사항", MenuType.LIST, ""));

    mvc.perform(get("/menu/6"))
        .andExpect(
            content()
                .string(
                    "{\"menuId\":6,\"priority\":1,\"name\":\"공지사항\",\"type\":\"LIST\",\"description\":\"\"}"))
        .andExpect(status().isOk())
        .andReturn();

    then(menuService).should(times(1)).getMenuInfoById(any());
  }
}
