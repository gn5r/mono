package jp.co.monocrea.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jp.co.monocrea.entity.User;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

  public PanacheQuery<User> search(Long id, String name, Sort sort) {
    List<String> condition = new ArrayList<>();
    Map<String, Object> params = new HashMap<>();

    if (id != null) {
      condition.add("id = :id");
      params.put("id", id);
    }

    if (name != null && !name.isBlank()) {
      condition.add("lower(name) like lower(:name)");
      params.put("name", "%" + name + "%");
    }

    if (condition.isEmpty()) {
      return findAll(sort);
    }

    String query = String.join(" and ", condition);
    return find(query, sort, params);
  }
}
