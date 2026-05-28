package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yahabibi.domain.user.User;
import com.yahabibi.domain.user.UserRepository;
import com.yahabibi.infrastructure.persistence.converter.UserConverter;
import com.yahabibi.infrastructure.persistence.dataobject.UserDO;
import com.yahabibi.infrastructure.persistence.mapper.UserMapper;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;
    private final UserConverter userConverter = new UserConverter();

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(id)
            .map(userMapper::selectById)
            .map(userConverter::toDomain);
    }

    @Override
    public List<User> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return userMapper.selectList(new LambdaQueryWrapper<UserDO>()
                .in(UserDO::getId, ids))
            .stream()
            .map(userConverter::toDomain)
            .toList();
    }

    @Override
    public Optional<User> findByWxOpenid(String wxOpenid) {
        if (wxOpenid == null || wxOpenid.isBlank()) {
            return Optional.empty();
        }
        UserDO dataObject = userMapper.selectOne(new LambdaQueryWrapper<UserDO>()
            .eq(UserDO::getWxOpenid, wxOpenid));
        return Optional.ofNullable(userConverter.toDomain(dataObject));
    }

    @Override
    public List<User> findCurators(int limit) {
        Page<UserDO> page = Page.of(1, Math.max(1, Math.min(limit, 20)));
        return userMapper.selectPage(page, new LambdaQueryWrapper<UserDO>()
                .eq(UserDO::getRole, "curator")
                .orderByDesc(UserDO::getExp)
                .orderByDesc(UserDO::getLikes)
                .orderByDesc(UserDO::getCreatedAt))
            .getRecords()
            .stream()
            .map(userConverter::toDomain)
            .toList();
    }

    @Override
    public User save(User user) {
        UserDO dataObject = userConverter.toDataObject(Objects.requireNonNull(user));
        userMapper.insert(dataObject);
        return userConverter.toDomain(dataObject);
    }

    @Override
    public User update(User user) {
        UserDO dataObject = userConverter.toDataObject(Objects.requireNonNull(user));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("User id is required for update");
        }
        userMapper.updateById(dataObject);
        return userConverter.toDomain(userMapper.selectById(dataObject.getId()));
    }

    @Override
    public void deleteById(Long id) {
        if (id != null) {
            userMapper.deleteById(id);
        }
    }
}
