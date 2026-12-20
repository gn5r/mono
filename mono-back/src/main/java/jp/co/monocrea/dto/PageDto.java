package jp.co.monocrea.dto;

import java.util.List;

public class PageDto<T> {
  private final int first;
  private final Integer prev;
  private final Integer next;
  private final int last;
  private final int pages;
  private final int items;
  private final List<T> data;

  public PageDto(
      int first, Integer prev, Integer next, int last, int pages, int items, List<T> data) {
    this.first = first;
    this.prev = prev;
    this.next = next;
    this.last = last;
    this.pages = pages;
    this.items = items;
    this.data = data;
  }

  public int getFirst() {
    return first;
  }

  public Integer getPrev() {
    return prev;
  }

  public Integer getNext() {
    return next;
  }

  public int getLast() {
    return last;
  }

  public int getPages() {
    return pages;
  }

  public int getItems() {
    return items;
  }

  public List<T> getData() {
    return data;
  }
}
