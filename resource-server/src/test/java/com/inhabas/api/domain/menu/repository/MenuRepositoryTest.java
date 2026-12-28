package com.inhabas.api.domain.menu.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.inhabas.api.auth.testAnnotation.DefaultDataJpaTest;
import com.inhabas.api.domain.menu.domain.Menu;
import com.inhabas.api.domain.menu.domain.MenuGroup;
import com.inhabas.api.domain.menu.domain.valueObject.MenuType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DefaultDataJpaTest
public class MenuRepositoryTest {

  @Autowired MenuRepository menuRepository;
  @Autowired TestEntityManager em;

  @BeforeEach
  public void setUp() {}

  @DisplayName("새로운 메뉴를 만든다.")
  @Test
  public void CreateNewMenu() {
    // given
    MenuGroup menuGroup1 = em.persist(new MenuGroup("IBAS"));
    Menu activityBoardMenu =
        new Menu(menuGroup1, 1, MenuType.LIST, "동아리 활동", "동아리원의 활동을 기록하는 게시판입니다.");

    // when
    Menu saveActivityMenu = menuRepository.save(activityBoardMenu);
    em.flush();

    // then
    assertThat(saveActivityMenu.getId()).isNotNull();
    assertThat(saveActivityMenu.getDateCreated()).isNotNull();
    assertThat(saveActivityMenu.getDateUpdated()).isNotNull();
    assertThat(saveActivityMenu)
        .usingRecursiveComparison()
        .ignoringFields("id", "dateCreated", "dateUpdated")
        .isEqualTo(activityBoardMenu);
  }

  @DisplayName("한 메뉴그룹에, priority 가 중복될 시 오류")
  @Test
  public void CannotSamePriorityValue() {
    /*
    이 테스트는 데이터베이스의 unique key 제약 조건을 검사함.
    하지만 현재 테스트는 h2 인메모리 방식으로 테이블을 생성해서 진행 중.
    실제 db 상태와는 무관함. 추후 테스트 방식을 고려해봐야함.
     */

    // given
    MenuGroup menuGroup1 = em.persist(new MenuGroup("IBAS"));
    MenuGroup menuGroup2 = em.persist(new MenuGroup("게시판 목록"));

    // 중복되지 않는 priority로 메뉴를 생성하고 저장
    Menu activityBoardMenu =
        new Menu(menuGroup1, 1, MenuType.LIST, "동아리 활동", "동아리원의 활동을 기록하는 게시판입니다.");
    Menu noticeBoardMenu = new Menu(menuGroup2, 1, MenuType.LIST, "공지사항", "동아리 공지를 게시하는 게시판입니다.");
    Menu freeBoardMenu =
        new Menu(menuGroup2, 2, MenuType.LIST, "자유게시판", "부원이 자유롭게 글을 작성할 수 있는 게시판입니다.");
    menuRepository.save(activityBoardMenu);
    menuRepository.save(noticeBoardMenu);
    menuRepository.save(freeBoardMenu);

    // when
    // 같은 그룹에서 동일한 priority로 메뉴를 생성하려 할 때 예외 발생.
    assertThrows(
        DataIntegrityViolationException.class,
        () ->
            menuRepository.save(
                new Menu(menuGroup2, 2, MenuType.LIST, "질문게시판", "궁금한 점을 질문하는 게시판입니다.")));
  }
}
