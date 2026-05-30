package com.example.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.alibaba.fastjson.JSONObject;

@Component
public class AmapUtils {

    private static final Logger log = LoggerFactory.getLogger(AmapUtils.class);

    @Value("${amap.key}")
    private String amapKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 根据坐标获取地址
     * @param location 经纬度，格式：经度,纬度
     * @return 格式化地址
     */
    public String getAddressByLocation(String location) {
        String url = "https://restapi.amap.com/v3/geocode/regeo?key=" + amapKey + "&location=" + location;

        try {
            String response = restTemplate.getForObject(url, String.class);
            JSONObject json = JSONObject.parseObject(response);

            if (json != null && "1".equals(json.getString("status"))) {
                JSONObject regeocode = json.getJSONObject("regeocode");
                if (regeocode != null) {
                    return regeocode.getString("formattedAddress");
                }
            }
            return "地址解析失败";
        } catch (Exception e) {
            log.error("地址解析失败，location={}", location, e);
            return "地址解析异常";
        }
    }

    /**
     * 根据坐标获取详细地址信息
     * @param location 经纬度
     * @return 详细地址对象
     */
    public JSONObject getAddressDetail(String location) {
        String url = "https://restapi.amap.com/v3/geocode/regeo?key=" + amapKey + "&location=" + location;

        try {
            String response = restTemplate.getForObject(url, String.class);
            return JSONObject.parseObject(response);
        } catch (Exception e) {
            log.error("获取地址详情失败，location={}", location, e);
            return null;
        }
    }

    /**
     * 搜索POI（景点/地点）
     * @param keywords 关键词
     * @param location 中心点坐标
     * @param radius 搜索半径（米）
     * @return POI列表
     */
    public JSONObject searchPOI(String keywords, String location, Integer radius) {
        String url = "https://restapi.amap.com/v3/place/around?key=" + amapKey
                + "&keywords=" + keywords
                + "&location=" + location
                + "&radius=" + (radius != null ? radius : 5000)
                + "&types=060000" // 060000 表示风景名胜
                + "&offset=20";

        try {
            String response = restTemplate.getForObject(url, String.class);
            return JSONObject.parseObject(response);
        } catch (Exception e) {
            log.error("搜索POI失败，keywords={}", keywords, e);
            return null;
        }
    }
}