package com.inhabas.api.domain;

import static com.inhabas.api.auth.domain.oauth2.member.domain.entity.MemberFixture.basicMember1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.inhabas.api.auth.domain.oauth2.member.domain.entity.Member;
import com.inhabas.api.auth.testAnnotation.DefaultDataJpaTest;
import com.inhabas.api.domain.menu.domain.Menu;
import com.inhabas.api.domain.menu.domain.MenuGroup;
import com.inhabas.api.domain.menu.domain.valueObject.MenuType;
import com.inhabas.api.domain.normalBoard.domain.NormalBoard;
import com.inhabas.api.domain.normalBoard.domain.NormalBoardExampleFixture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DefaultDataJpaTest
public class BaseEntityTest {

  private static final LocalDateTime PAST = LocalDateTime.of(2020, 1, 1, 0, 0, 0);

  @Autowired TestEntityManager em;

  NormalBoard board;

  @BeforeEach
  public void setUp() {
    Member writer = em.persist(basicMember1());
    MenuGroup boardMenuGroup = em.persist(new MenuGroup("게시판"));
    Menu freeBoardMenu =
        em.persist(
            Menu.builder()
                .menuGroup(boardMenuGroup)
                .priority(2)
                .type(MenuType.LIST)
                .name("자유게시판")
                .description("부원이 자유롭게 사용할 수 있는 게시판입니다.")
                .build());
    board = NormalBoardExampleFixture.getBoard1(freeBoardMenu).writtenBy(writer, NormalBoard.class);
  }

  @DisplayName("저장하면 생성 시각과 수정 시각이 자동으로 기록된다.")
  @Test
  public void createdTimeTest() {
    // when
    NormalBoard saved = em.persistFlushFind(board);

    // then
    assertThat(saved.getDateCreated())
        .isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
    assertThat(saved.getDateUpdated())
        .isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
  }

  @DisplayName("수정하면 수정 시각만 갱신되고 생성 시각은 유지된다.")
  @Test
  public void updatedTimeTest() {
    // given
    Long boardId = em.persistAndGetId(board, Long.class);
    em.flush();
    em.getEntityManager()
        .createNativeQuery(
            "UPDATE BaseBoard SET dateCreated = :past, dateUpdated = :past WHERE id = :id")
        .setParameter("past", PAST)
        .setParameter("id", boardId)
        .executeUpdate();
    em.clear();

    // when
    em.find(NormalBoard.class, boardId).updateText("title2", "modified content");
    em.flush();
    em.clear();

    // then
    NormalBoard found = em.find(NormalBoard.class, boardId);
    assertThat(found.getTitle()).isEqualTo("title2");
    assertThat(found.getDateCreated()).isEqualTo(PAST);
    assertThat(found.getDateUpdated())
        .isCloseTo(LocalDateTime.now(), within(1, ChronoUnit.MINUTES));
  }
}
