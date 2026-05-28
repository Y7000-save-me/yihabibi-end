package com.yahabibi.domain.user;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

public interface UserRepository {

    Optional<User> findById(Long id);

    List<User> findByIds(Collection<Long> ids);

    Optional<User> findByWxOpenid(String wxOpenid);

    List<User> findCurators(int limit);

    User save(User user);

    User update(User user);

    void deleteById(Long id);
}
