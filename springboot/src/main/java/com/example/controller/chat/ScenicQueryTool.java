package com.example.controller.chat;

import com.example.entity.scenic.Scenic;
import com.example.mapper.scenic.ScenicMapper;
import com.example.service.scenic.ScenicService;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 查询景点信息的工具类
 * 用于AI通过函数调用获取景点数据
 */
@Component
public class ScenicQueryTool implements Function<ScenicQueryTool.Request, String> {

    private static final Logger log = LoggerFactory.getLogger(ScenicQueryTool.class);

    @Resource
    private ScenicService scenicService;

    @Resource
    private ScenicMapper scenicMapper;

    /**
     * 请求参数定义
     */
    public record Request(
            @JsonProperty(required = false)
            @JsonPropertyDescription("景点名称，支持模糊搜索")
            String name,

            @JsonProperty(required = false)
            @JsonPropertyDescription("主题类型ID")
            Integer themeId,

            @JsonProperty(required = false)
            @JsonPropertyDescription("是否只查询推荐的景点，true=推荐，false/null=全部")
            Boolean onlyRecommend,

            @JsonProperty(required = false)
            @JsonPropertyDescription("排序方式：rating-按评分，visitCount-按访问量，name-按名称")
            String orderBy,

            @JsonProperty(required = false)
            @JsonPropertyDescription("返回结果数量限制，默认5")
            Integer limit
    ) {}

    @Override
    public String apply(Request request) {
        try {
            // 先加载所有景点评分（scenic_comment 表 AVG）
            Map<Integer, Double> ratingMap = loadRatingMap();

            // 先尝试按名称搜索（精确 + 模糊）
            List<Scenic> scenics;
            if (request.name() != null && !request.name().isEmpty()) {
                Scenic nameCondition = new Scenic();
                nameCondition.setName(request.name());
                scenics = scenicService.selectAll(nameCondition);
                // 名称搜索无结果时降级为查询所有
                if (scenics.isEmpty()) {
                    scenics = scenicService.selectAll(new Scenic());
                }
            } else {
                scenics = scenicService.selectAll(new Scenic());
            }

            // 应用评分
            scenics.forEach(s -> {
                Double avg = ratingMap.get(s.getId());
                s.setRating(avg != null ? BigDecimal.valueOf(avg) : BigDecimal.valueOf(5.0));
            });

            // 过滤主题
            if (request.themeId() != null) {
                scenics = new ArrayList<>(scenics.stream()
                        .filter(s -> request.themeId().equals(s.getThemeId()))
                        .toList());
            }

            // 过滤推荐景点
            if (Boolean.TRUE.equals(request.onlyRecommend())) {
                scenics = new ArrayList<>(scenics.stream()
                        .filter(s -> "是".equals(s.getRecommend()))
                        .toList());
                // 推荐的景点结果为空时降级为所有景点
                if (scenics.isEmpty()) {
                    scenics = scenicService.selectAll(new Scenic());
                }
            }

            // 如果全部过滤后仍为空，返回所有景点
            if (scenics.isEmpty()) {
                scenics = scenicService.selectAll(new Scenic());
            }

            // 排序
            if (request.orderBy() != null) {
                switch (request.orderBy()) {
                    case "rating":
                        scenics.sort((a, b) -> {
                            BigDecimal ar = a.getRating() == null ? BigDecimal.ZERO : a.getRating();
                            BigDecimal br = b.getRating() == null ? BigDecimal.ZERO : b.getRating();
                            return br.compareTo(ar);
                        });
                        break;
                    case "visitCount":
                        scenics.sort((a, b) -> {
                            Integer aCount = a.getVisitCount();
                            Integer bCount = b.getVisitCount();
                            int av = aCount == null ? 0 : aCount;
                            int bv = bCount == null ? 0 : bCount;
                            return bv - av;
                        });
                        break;
                    case "name":
                        scenics.sort((a, b) -> {
                            String an = a.getName() == null ? "" : a.getName();
                            String bn = b.getName() == null ? "" : b.getName();
                            return an.compareTo(bn);
                        });
                        break;
                }
            }

            // 限制返回数量
            Integer limitVal = request.limit();
            int limit = limitVal != null && limitVal > 0 ? limitVal : 5;
            List<Scenic> limitedList = new ArrayList<>(scenics.stream().limit(limit).toList());

            // 格式化为易读的文本 + 卡片数据
            StringBuilder result = new StringBuilder();
            String sourceNote = "";
            if (scenics.size() > limitedList.size()) {
                sourceNote = String.format("（共 %d 个相关景点，展示前 %d 个）", scenics.size(), limitedList.size());
            }
            result.append("查询结果：\n\n");

            for (int i = 0; i < limitedList.size(); i++) {
                Scenic s = limitedList.get(i);
                // 输出卡片格式 [SCENIC: id, name, rating, desc, cover]
                String desc = s.getDescription();
                String shortDesc = desc != null && desc.length() > 30 ? desc.substring(0, 30) + "..." : (desc != null ? desc : "");
                String cover = s.getCover() != null ? s.getCover() : "";
                result.append(String.format("[SCENIC: %d, %s, %.1f, %s, %s]\n",
                        s.getId(),
                        s.getName() != null ? s.getName() : "未知",
                        s.getRating() != null ? s.getRating().doubleValue() : 5.0,
                        shortDesc,
                        cover
                ));
                // 补充详细信息
                if (s.getAddress() != null && !s.getAddress().isEmpty()) {
                    result.append(String.format("📍 %s\n", s.getAddress()));
                }
                if (s.getTicket() != null && !s.getTicket().isEmpty()) {
                    result.append(String.format("🎫 %s\n", s.getTicket()));
                }
                if (s.getVisitCount() != null) {
                    result.append(String.format("👥 %d人游览\n", s.getVisitCount()));
                }
                result.append("\n");
            }

            if (sourceNote.length() > 0) {
                result.append(sourceNote).append("\n");
            }
            result.append("\n💡 点击上方卡片查看景点详情！");

            if (scenics.isEmpty()) {
                result = new StringBuilder("没有找到符合条件的景点，为您展示所有热门景点：\n\n[SCENIC: 3, 天安门广场, 4.2, 北京市中心·红色旅游经典, ]\n[SCENIC: 4, 中国人民革命军事博物馆, 4.8, 大型兵器陈列, ]\n[SCENIC: 5, 新文化运动纪念馆（北大红楼）, 4.7, 五四运动发源地, ]\n\n点击卡片查看详情！");
            }

            return result.toString();

        } catch (Exception e) {
            return "查询景点信息失败：" + e.getMessage();
        }
    }

    /**
     * 从 scenic_comment 表加载平均评分，无评论时默认 5.0
     */
    private Map<Integer, Double> loadRatingMap() {
        try {
            List<Map<String, Object>> rows = scenicMapper.selectAvgRatingGroupByScenic();
            Map<Integer, Double> map = new HashMap<>();
            for (Map<String, Object> row : rows) {
                Object[] values = row.values().toArray();
                if (values.length >= 2) {
                    Number scenicId = (Number) values[0];
                    Number avgScore = (Number) values[1];
                    if (scenicId != null && avgScore != null) {
                        map.put(scenicId.intValue(), avgScore.doubleValue());
                    }
                }
            }
            return map;
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}