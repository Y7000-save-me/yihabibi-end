package com.yahabibi.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yahabibi.domain.restaurant.TagEvidence;
import com.yahabibi.domain.restaurant.TagEvidenceRepository;
import com.yahabibi.infrastructure.persistence.converter.TagEvidenceConverter;
import com.yahabibi.infrastructure.persistence.dataobject.TagEvidenceDO;
import com.yahabibi.infrastructure.persistence.mapper.TagEvidenceMapper;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TagEvidenceRepositoryImpl implements TagEvidenceRepository {

    private final TagEvidenceMapper tagEvidenceMapper;
    private final TagEvidenceConverter tagEvidenceConverter = new TagEvidenceConverter();

    @Override
    public Optional<TagEvidence> findByRestaurantIdAndUserIdAndDimension(Long restaurantId, Long userId,
                                                                          String dimension) {
        if (restaurantId == null || userId == null || dimension == null || dimension.isBlank()) {
            return Optional.empty();
        }
        TagEvidenceDO dataObject = tagEvidenceMapper.selectOne(new LambdaQueryWrapper<TagEvidenceDO>()
            .eq(TagEvidenceDO::getRestaurantId, restaurantId)
            .eq(TagEvidenceDO::getUserId, userId)
            .eq(TagEvidenceDO::getDimension, dimension));
        return Optional.ofNullable(tagEvidenceConverter.toDomain(dataObject));
    }

    @Override
    public List<TagEvidence> findByRestaurantId(Long restaurantId) {
        if (restaurantId == null) {
            return List.of();
        }
        return tagEvidenceMapper.selectList(new LambdaQueryWrapper<TagEvidenceDO>()
                .eq(TagEvidenceDO::getRestaurantId, restaurantId))
            .stream()
            .map(tagEvidenceConverter::toDomain)
            .toList();
    }

    @Override
    public List<Long> findRestaurantIdsWithEvidence(int limit) {
        return tagEvidenceMapper.selectObjs(new LambdaQueryWrapper<TagEvidenceDO>()
                .select(TagEvidenceDO::getRestaurantId)
                .groupBy(TagEvidenceDO::getRestaurantId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 1000))))
            .stream()
            .map(value -> ((Number) value).longValue())
            .toList();
    }

    @Override
    public TagEvidence save(TagEvidence evidence) {
        TagEvidenceDO dataObject = tagEvidenceConverter.toDataObject(Objects.requireNonNull(evidence));
        tagEvidenceMapper.insert(dataObject);
        return tagEvidenceConverter.toDomain(dataObject);
    }

    @Override
    public TagEvidence update(TagEvidence evidence) {
        TagEvidenceDO dataObject = tagEvidenceConverter.toDataObject(Objects.requireNonNull(evidence));
        if (dataObject.getId() == null) {
            throw new IllegalArgumentException("Tag evidence id is required for update");
        }
        tagEvidenceMapper.updateById(dataObject);
        return tagEvidenceConverter.toDomain(tagEvidenceMapper.selectById(dataObject.getId()));
    }
}
