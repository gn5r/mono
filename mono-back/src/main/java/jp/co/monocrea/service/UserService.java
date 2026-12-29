package jp.co.monocrea.service;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import jp.co.monocrea.dto.PageDto;
import jp.co.monocrea.entity.User;
import jp.co.monocrea.repository.UserRepository;

@ApplicationScoped
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Transactional
  public User getUserById(Long id) {
    return userRepository.findById(id);
  }

  @Transactional
  public PageDto<User> search(String sortKey, Integer page, Integer perPage, Long id, String name) {
    Sort sort = createSort(sortKey);

    PanacheQuery<User> query = userRepository.search(id, name, sort);
    Long count = query.count();

    if (page == null) {
      List<User> users = query.list();
      return new PageDto<User>(1, null, null, 1, 1, count.intValue(), users);
    }

    int size = perPage != null ? perPage : 10;
    List<User> users = query.page(Page.of(page - 1, size)).list();
    int total = (int) Math.ceil((double) count / size);
    Integer prev = (page > 1) ? page - 1 : null;
    Integer next = (page < total) ? page + 1 : null;

    return new PageDto<>(1, prev, next, total, total, count.intValue(), users);
  }

  @Transactional
  public User create(User user) {
    User entity = userRepository.findById(user.getId().longValue());
    if (entity != null) {
      return null;
    }
    userRepository.persist(user);
    return user;
  }

  @Transactional
  public User update(Long id, User user) {
    User entity = userRepository.findById(id);
    if (entity == null) {
      return null;
    }
    entity.setName(user.getName());
    return entity;
  }

  @Transactional
  public User delete(Long id) {
    User entity = userRepository.findById(id);
    if (entity == null) {
      return null;
    }
    userRepository.delete(entity);
    return entity;
  }

  private Sort createSort(String sortKey) {
    Sort sort = Sort.by("id", Sort.Direction.Ascending);

    if (sortKey != null && !sortKey.isBlank()) {
      if (sortKey.startsWith("-")) {
        sort = Sort.by(sortKey.substring(1), Sort.Direction.Descending);
      } else {
        sort = Sort.by(sortKey, Sort.Direction.Ascending);
      }
    }
    return sort;
  }
}
