package com.inhabas.api.domain.normalBoard.domain;

public enum NormalBoardType {
  NOTICE("notice", 4),
  STORAGE("storage", 8);

  private final String boardType;
  private final int menuId;

  NormalBoardType(String boardType, int menuId) {
    this.boardType = boardType;
    this.menuId = menuId;
  }

  public String getBoardType() {
    return boardType;
  }

  public int getMenuId() {
    return menuId;
  }
}
