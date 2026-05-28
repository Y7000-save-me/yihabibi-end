package com.yahabibi.infrastructure.seed;

import com.yahabibi.infrastructure.persistence.dataobject.RestaurantDO;
import com.yahabibi.infrastructure.persistence.dataobject.SeedProgressDO;
import com.yahabibi.infrastructure.persistence.mapper.RestaurantMapper;
import com.yahabibi.infrastructure.persistence.mapper.SeedProgressMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class AmapSeedDataCollector {

    private static final int PAGE_SIZE = 25;
    private static final int MAX_PAGE = 8;
    private static final long REQUEST_INTERVAL_MS = 300L;
    private static final List<String> HALAL_STRONG_SIGNALS = List.of(
        "清真", "穆斯林", "回民", "回族", "halal", "qingzhen", "伊斯兰", "islam"
    );
    private static final List<String> HALAL_CUISINE_SIGNALS = List.of(
        "兰州拉面", "兰州牛肉面", "兰州牛肉拉面", "青海拉面", "西北拉面",
        "新疆餐厅", "新疆菜", "新疆大盘鸡", "烤全羊", "手抓饭", "羊肉泡馍",
        "维吾尔", "维族", "土耳其", "阿拉伯", "马记", "马氏"
    );
    private static final List<String> EXCLUDE_SIGNALS = List.of(
        "猪", "酒吧", "酒庄", "啤酒", "日料", "寿司", "烧腊", "叉烧", "粤菜"
    );

    private final RestaurantMapper restaurantMapper;
    private final SeedProgressMapper seedProgressMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${amap.key:}")
    private String amapKey;

    public SeedResult collect(String[] adcodes, String[] keywords) {
        if (amapKey == null || amapKey.isBlank() || "your_amap_key".equals(amapKey)) {
            return new SeedResult(0, 0, 0, 0, 0);
        }
        int apiCalls = 0;
        int filteredOut = 0;
        int duplicated = 0;
        int inserted = 0;
        Set<String> seenPoiIds = new HashSet<>();
        for (String adcode : adcodes) {
            int adcodeApiCalls = 0;
            int adcodeRawPois = 0;
            int adcodeRestaurants = 0;
            markProgressStarted(adcode);
            try {
                for (String keyword : keywords) {
                    int page = 1;
                    while (page <= MAX_PAGE) {
                        Map<?, ?> response = callApi(keyword, adcode, page);
                        apiCalls++;
                        adcodeApiCalls++;
                        if (response == null || !"1".equals(string(response.get("status")))) {
                            break;
                        }
                        List<?> pois = list(response.get("pois"));
                        if (pois.isEmpty()) {
                            break;
                        }
                        for (Object item : pois) {
                            Map<?, ?> poi = map(item);
                            if (poi == null) {
                                filteredOut++;
                                continue;
                            }
                            String poiId = string(poi.get("id"));
                            if (poiId.isBlank() || !seenPoiIds.add(poiId)) {
                                duplicated++;
                                continue;
                            }
                            adcodeRawPois++;
                            if (restaurantMapper.existsByAmapPoiId(poiId)) {
                                duplicated++;
                                continue;
                            }
                            RestaurantDO restaurant = toRestaurant(poi);
                            if (restaurant == null) {
                                filteredOut++;
                                continue;
                            }
                            restaurantMapper.insert(restaurant);
                            inserted++;
                            adcodeRestaurants++;
                        }
                        if (pois.size() < PAGE_SIZE) {
                            break;
                        }
                        page++;
                        sleep();
                    }
                    sleep();
                }
                markProgressCompleted(adcode, keywords, adcodeApiCalls, adcodeRawPois, adcodeRestaurants);
            } catch (RuntimeException ex) {
                markProgressFailed(adcode, ex.getMessage());
                throw ex;
            }
        }
        return new SeedResult(apiCalls, seenPoiIds.size(), filteredOut, duplicated, inserted);
    }

    private Map<?, ?> callApi(String keyword, String adcode, int page) {
        String url = UriComponentsBuilder.fromHttpUrl("https://restapi.amap.com/v3/place/text")
            .queryParam("key", amapKey)
            .queryParam("keywords", keyword)
            .queryParam("types", "050000")
            .queryParam("city", adcode)
            .queryParam("citylimit", "true")
            .queryParam("offset", PAGE_SIZE)
            .queryParam("page", page)
            .queryParam("extensions", "all")
            .toUriString();
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception ex) {
            return Map.of("pois", List.of());
        }
    }

    private void markProgressStarted(String adcode) {
        SeedProgressDO progress = progress(adcode);
        progress.setStatus("in_progress");
        progress.setStartedAt(LocalDateTime.now());
        progress.setCompletedAt(null);
        progress.setErrorMsg("");
        progress.setUpdatedAt(LocalDateTime.now());
        saveProgress(progress);
    }

    private void markProgressCompleted(String adcode, String[] keywords, int apiCalls, int rawPois, int restaurants) {
        SeedProgressDO progress = progress(adcode);
        progress.setStatus("completed");
        progress.setKeywordsDone(jsonArray(keywords));
        progress.setPoiCount(rawPois);
        progress.setRestaurantCount(restaurants);
        progress.setApiCalls(apiCalls);
        progress.setErrorMsg("");
        progress.setCompletedAt(LocalDateTime.now());
        progress.setUpdatedAt(LocalDateTime.now());
        saveProgress(progress);
    }

    private void markProgressFailed(String adcode, String errorMessage) {
        SeedProgressDO progress = progress(adcode);
        progress.setStatus("failed");
        progress.setErrorMsg(errorMessage == null ? "" : errorMessage.substring(0, Math.min(500, errorMessage.length())));
        progress.setCompletedAt(LocalDateTime.now());
        progress.setUpdatedAt(LocalDateTime.now());
        saveProgress(progress);
    }

    private SeedProgressDO progress(String adcode) {
        SeedProgressDO progress = seedProgressMapper.selectById(adcode);
        if (progress != null) {
            return progress;
        }
        progress = new SeedProgressDO();
        progress.setAdcode(adcode);
        progress.setCityName(adcode);
        progress.setProvince("");
        progress.setPriority(2);
        progress.setStatus("pending");
        progress.setPoiCount(0);
        progress.setRestaurantCount(0);
        progress.setApiCalls(0);
        progress.setErrorMsg("");
        progress.setCreatedAt(LocalDateTime.now());
        progress.setUpdatedAt(progress.getCreatedAt());
        return progress;
    }

    private void saveProgress(SeedProgressDO progress) {
        if (seedProgressMapper.selectById(progress.getAdcode()) == null) {
            seedProgressMapper.insert(progress);
        } else {
            seedProgressMapper.updateById(progress);
        }
    }

    private static RestaurantDO toRestaurant(Map<?, ?> poi) {
        String name = string(poi.get("name"));
        if (name.isBlank()) {
            return null;
        }
        HalalConfidence confidence = judge(poi);
        if (confidence == HalalConfidence.LOW || confidence == HalalConfidence.EXCLUDED) {
            return null;
        }
        Map<?, ?> bizExt = map(poi.get("biz_ext"));
        RestaurantDO restaurant = new RestaurantDO();
        restaurant.setAmapPoiId(string(poi.get("id")));
        restaurant.setName(name);
        restaurant.setProvince(string(poi.get("pname")));
        restaurant.setCity(string(poi.get("cityname")));
        restaurant.setDistrict(string(poi.get("adname")));
        restaurant.setAddress(string(poi.get("address")));
        if (!setLocation(restaurant, string(poi.get("location")))) {
            return null;
        }
        restaurant.setAvgPrice(cost(bizExt));
        restaurant.setIntro("");
        restaurant.setBusinessStatus("营业中");
        restaurant.setCover(firstPhotoUrl(list(poi.get("photos"))));
        restaurant.setHotDiscussions(0);
        restaurant.setEvidenceSummary("");
        restaurant.setSubmittedBy(0L);
        restaurant.setStatus("pending");
        restaurant.setAmapRating(rating(bizExt));
        restaurant.setPhone(string(poi.get("tel")));
        restaurant.setCuisineType(inferCuisineType(name, string(poi.get("type"))));
        restaurant.setHalalConfidence(confidence.name().toLowerCase(Locale.ROOT));
        restaurant.setOpentime(string(bizExt == null ? null : bizExt.get("opentime_today")));
        restaurant.setDataSource("amap_seed");
        restaurant.setCreatedAt(LocalDateTime.now());
        restaurant.setUpdatedAt(restaurant.getCreatedAt());
        return restaurant;
    }

    private static boolean setLocation(RestaurantDO restaurant, String location) {
        if (location == null || !location.contains(",")) {
            return false;
        }
        String[] parts = location.split(",", 2);
        try {
            restaurant.setLongitude(new BigDecimal(parts[0]));
            restaurant.setLatitude(new BigDecimal(parts[1]));
            return true;
        } catch (NumberFormatException ignored) {
            // Keep coordinates empty when Amap returns an unexpected value.
            return false;
        }
    }

    private static int cost(Map<?, ?> bizExt) {
        if (bizExt == null) {
            return 0;
        }
        try {
            String cost = string(bizExt.get("cost"));
            return cost.isBlank() ? 0 : Integer.parseInt(cost);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String firstPhotoUrl(List<?> photos) {
        if (photos.isEmpty()) {
            return "";
        }
        Map<?, ?> first = map(photos.get(0));
        return first == null ? "" : string(first.get("url"));
    }

    private static BigDecimal rating(Map<?, ?> bizExt) {
        if (bizExt == null) {
            return null;
        }
        try {
            String rating = string(bizExt.get("rating"));
            return rating.isBlank() ? null : new BigDecimal(rating);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String inferCuisineType(String name, String amapType) {
        String text = (name + " " + amapType).toLowerCase(Locale.ROOT);
        if (text.contains("清真")) {
            return "清真菜";
        }
        if (text.matches(".*兰州.*(拉面|牛肉面).*") || text.matches(".*(青海|西宁).*拉面.*")) {
            return "兰州拉面";
        }
        if (text.contains("新疆") || text.contains("大盘鸡")) {
            return "新疆菜";
        }
        if (text.matches(".*(烤全羊|烤肉|烧烤).*")) {
            return "清真烧烤";
        }
        if (text.matches(".*(手抓饭|泡馍|肉夹馍).*")) {
            return "西北菜";
        }
        if (containsAny(text, HALAL_STRONG_SIGNALS)) {
            return "清真菜";
        }
        return "";
    }

    private static HalalConfidence judge(Map<?, ?> poi) {
        String typecode = string(poi.get("typecode"));
        String searchableText = searchableText(poi);
        if ("050105".equals(typecode) || containsAny(searchableText, HALAL_STRONG_SIGNALS)) {
            return HalalConfidence.HIGH;
        }
        if (containsAny(searchableText, EXCLUDE_SIGNALS)) {
            return HalalConfidence.EXCLUDED;
        }
        if (containsAny(searchableText, HALAL_CUISINE_SIGNALS)) {
            return HalalConfidence.MEDIUM;
        }
        return HalalConfidence.LOW;
    }

    private static boolean containsAny(String searchableText, List<String> signals) {
        for (String signal : signals) {
            if (searchableText.contains(signal.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static String searchableText(Map<?, ?> poi) {
        return (string(poi.get("name")) + " "
            + string(poi.get("type")) + " "
            + string(poi.get("typecode")) + " "
            + string(poi.get("address")) + " "
            + string(poi.get("tag")) + " "
            + string(poi.get("business_area")))
            .toLowerCase(Locale.ROOT);
    }

    private static void sleep() {
        try {
            Thread.sleep(REQUEST_INTERVAL_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static String jsonArray(String[] values) {
        if (values == null || values.length == 0) {
            return "[]";
        }
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append('"')
                .append(values[i].replace("\\", "\\\\").replace("\"", "\\\""))
                .append('"');
        }
        return builder.append(']').toString();
    }

    private static Map<?, ?> map(Object value) {
        return value instanceof Map<?, ?> map ? map : null;
    }

    private static List<?> list(Object value) {
        return value instanceof List<?> list ? list : List.of();
    }

    private static String string(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString().trim();
        return text.isBlank() || "[]".equals(text) || "[ ]".equals(text) ? "" : text;
    }

    private enum HalalConfidence {
        HIGH,
        MEDIUM,
        LOW,
        EXCLUDED
    }
}
